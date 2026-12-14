package cn.oyzh.common.driver;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 驱动版本号比较与版本线推导。
 *
 * <p>数字段按自然数比较：{@code 2.5.10 > 2.5.9}、{@code 42.7.15 > 42.7.4}；
 * 末尾的 {@code .0} 忽略，所以 {@code 1.0} 与 {@code 1.0.0} 相等。发行后缀
 * （{@code RELEASE}/{@code Final}/{@code ga}）也忽略，预发布后缀按
 * {@code alpha < beta < milestone < rc < snapshot < 正式版} 排序。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public final class DriverVersions {

    /**
     * 版本号中的数字段与字母段。
     */
    private static final Pattern SEGMENT = Pattern.compile("\\d+|[A-Za-z]+");

    /**
     * 正式版后缀不参与比较。
     */
    private static final int RELEASE_RANK = 0;

    /**
     * 未知后缀排在正式版之后。
     */
    private static final int UNKNOWN_RANK = 5;

    /**
     * 常见预发布/发行后缀的排序权重。
     */
    private static final Map<String, Integer> QUALIFIERS = Map.ofEntries(
            Map.entry("a", -50), Map.entry("alpha", -50),
            Map.entry("b", -40), Map.entry("beta", -40),
            Map.entry("m", -30), Map.entry("milestone", -30),
            Map.entry("rc", -20), Map.entry("cr", -20),
            Map.entry("snapshot", -10),
            Map.entry("final", RELEASE_RANK), Map.entry("ga", RELEASE_RANK),
            Map.entry("release", RELEASE_RANK),
            Map.entry("sp", 10));

    /**
     * 构造DriverVersions实例
     */
    private DriverVersions() {
    }

    /**
     * 版本号自然排序比较器。
     *
     * @return 比较器
     */
    public static Comparator<String> comparator() {
        return DriverVersions::compare;
    }

    /**
     * 比较两个版本号。
     *
     * @param left  左侧版本
     * @param right 右侧版本
     * @return 负数、0 或正数
     */
    public static int compare(String left, String right) {
        List<Item> partsA = items(left);
        List<Item> partsB = items(right);
        int length = Math.max(partsA.size(), partsB.size());
        for (int i = 0; i < length; i++) {
            Item partA = i < partsA.size() ? partsA.get(i) : null;
            Item partB = i < partsB.size() ? partsB.get(i) : null;
            if (partA == null && partB == null) {
                continue;
            }
            if (partA == null) {
                return -compareWithMissing(partB);
            }
            if (partB == null) {
                return compareWithMissing(partA);
            }
            int result = compareItem(partA, partB);
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    /**
     * 推导版本线：{@code 7.1.0 -> 7.1.}，{@code 4 -> 4}。
     *
     * <p>用于「同一版本线内可接受」的宽松校验，避免补丁升级也要求重装驱动。</p>
     *
     * @param version 版本号
     * @return 版本线前缀
     */
    public static String lineOf(String version) {
        if (version == null || version.isBlank()) {
            return "";
        }
        String value = version.trim();
        int first = value.indexOf('.');
        if (first < 0) {
            return value;
        }
        int second = value.indexOf('.', first + 1);
        if (second < 0) {
            return value;
        }
        return value.substring(0, second + 1);
    }

    /**
     * 判断两个版本是否同一版本线。
     *
     * @param expected  期望版本
     * @param installed 已安装版本
     * @return 同一版本线返回 true
     */
    public static boolean sameLine(String expected, String installed) {
        String line = lineOf(expected);
        return !line.isEmpty() && installed != null && installed.trim().startsWith(line);
    }

    /**
     * 把版本文本切为可比较项。
     *
     * @param version 版本号
     * @return 比较项列表
     */
    private static List<Item> items(String version) {
        List<Item> items = new ArrayList<>();
        if (version == null || version.isBlank()) {
            return items;
        }
        Matcher matcher = SEGMENT.matcher(version.trim().toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String text = matcher.group();
            if (text.chars().allMatch(Character::isDigit)) {
                items.add(Item.numeric(new BigInteger(text)));
                continue;
            }
            Integer rank = QUALIFIERS.get(text);
            if (rank == null) {
                items.add(Item.qualifier(UNKNOWN_RANK, text));
            } else if (rank != RELEASE_RANK) {
                items.add(Item.qualifier(rank, text));
            }
        }
        while (!items.isEmpty() && items.getLast().numeric()
                && items.getLast().number().signum() == 0) {
            items.removeLast();
        }
        return items;
    }

    /**
     * 比较两个版本项。
     *
     * @param left  左项
     * @param right 右项
     * @return 比较结果
     */
    private static int compareItem(Item left, Item right) {
        if (left.numeric() && right.numeric()) {
            return left.number().compareTo(right.number());
        }
        if (left.numeric()) {
            return 1;
        }
        if (right.numeric()) {
            return -1;
        }
        int rank = Integer.compare(left.rank(), right.rank());
        if (rank != 0 || left.rank() != UNKNOWN_RANK) {
            return rank;
        }
        return left.text().compareTo(right.text());
    }

    /**
     * 与「缺省项」比较。末尾数字 0 已在解析阶段去掉，剩余数字段均为正；
     * 预发布后缀比正式版低，其他后缀比正式版高。
     *
     * @param item 版本项
     * @return 比较结果
     */
    private static int compareWithMissing(Item item) {
        if (item.numeric()) {
            return item.number().signum();
        }
        return Integer.signum(item.rank());
    }

    /**
     * 版本比较项。
     *
     * @param numeric 是否数字段
     * @param number  数字值
     * @param rank    后缀权重
     * @param text    后缀文本
     */
    private record Item(boolean numeric, BigInteger number, int rank, String text) {

        /**
         * 数字段。
         *
         * @param value 数值
         * @return 比较项
         */
        static Item numeric(BigInteger value) {
            return new Item(true, value, 0, value.toString());
        }

        /**
         * 后缀段。
         *
         * @param rank 权重
         * @param text 文本
         * @return 比较项
         */
        static Item qualifier(int rank, String text) {
            return new Item(false, BigInteger.ZERO, rank, text);
        }
    }
}
