package cn.oyzh.common.driver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 驱动版本号比较与版本线推导。
 *
 * <p>版本号不做 Maven 语义比较，按自然段比较：{@code 2.5.10 > 2.5.9}、
 * {@code 42.7.15 > 42.7.4}；字母段按忽略大小写比较。</p>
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
     * 切出版本号中的数字段与字母段，分隔符（.、-、_ 等）忽略。
     *
     * @param version 版本号
     * @return 段列表
     */
    private static List<String> segments(String version) {
        List<String> segments = new ArrayList<>();
        if (version == null || version.isBlank()) {
            return segments;
        }
        Matcher matcher = SEGMENT.matcher(version.trim());
        while (matcher.find()) {
            segments.add(matcher.group());
        }
        return segments;
    }

    /**
     * 比较两个版本号。
     *
     * <p>缺省段按 0 补齐，因此 {@code 2.5} 与 {@code 2.5.0} 相等；
     * 字母段（如 {@code -beta}）按忽略大小写的字符串比较。</p>
     *
     * @param left  左侧版本
     * @param right 右侧版本
     * @return 负数、0 或正数
     */
    public static int compare(String left, String right) {
        List<String> partsA = segments(left);
        List<String> partsB = segments(right);
        int length = Math.max(partsA.size(), partsB.size());
        for (int i = 0; i < length; i++) {
            String partA = i < partsA.size() ? partsA.get(i) : "";
            String partB = i < partsB.size() ? partsB.get(i) : "";
            boolean numericA = !partA.isEmpty() && partA.chars().allMatch(Character::isDigit);
            boolean numericB = !partB.isEmpty() && partB.chars().allMatch(Character::isDigit);
            if (partA.isEmpty() && numericB) {
                partA = "0";
                numericA = true;
            } else if (partB.isEmpty() && numericA) {
                partB = "0";
                numericB = true;
            }
            int result;
            if (numericA && numericB) {
                result = Long.compare(Long.parseLong(partA), Long.parseLong(partB));
            } else {
                result = partA.compareToIgnoreCase(partB);
            }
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
}
