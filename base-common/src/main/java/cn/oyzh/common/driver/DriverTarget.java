package cn.oyzh.common.driver;

import cn.oyzh.common.util.StringUtil;

/**
 * 驱动某个版本所服务的服务端版本范围。
 *
 * <p>与 JDBC 驱动清单的 {@code serverVersionMin} / {@code serverVersionMaxExclusive}
 * 同义，只是粒度细到「协议驱动的单个版本」：协议驱动与类库强绑定，同一个协议的不同版本
 * 可能连的是不同代的服务端（MongoDB 4.7.2 能连 2.6，4.8 起下限抬到 3.6，5.x 又抬到 4.2），
 * 这种不兼容只能按版本声明，不能只写在驱动总的 {@code notes} 里。</p>
 *
 * <p>两个边界都为空表示不限制；只填下限时展示为 {@code 2.6+}。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class DriverTarget {

    /**
     * 最低服务端版本（含）。
     */
    private String serverMin;

    /**
     * 最高服务端版本（不含）。
     */
    private String serverMaxExclusive;

    /**
     * 该版本的适用说明，用于驱动页展示（语言跟随清单）。
     */
    private String notes;

    /**
     * 获取最低服务端版本
     *
     * @return 获取到的最低服务端版本
     */
    public String getServerMin() {
        return this.serverMin;
    }

    /**
     * 设置服务Min。
     *
     * @param serverMin 服务Min。
     */
    public void setServerMin(String serverMin) {
        this.serverMin = serverMin;
    }

    /**
     * 获取最高服务端版本（不含）
     *
     * @return 获取到的最高服务端版本
     */
    public String getServerMaxExclusive() {
        return this.serverMaxExclusive;
    }

    /**
     * 设置服务MaxExclusive。
     *
     * @param serverMaxExclusive 服务MaxExclusive。
     */
    public void setServerMaxExclusive(String serverMaxExclusive) {
        this.serverMaxExclusive = serverMaxExclusive;
    }

    /**
     * 获取适用说明
     *
     * @return 获取到的适用说明
     */
    public String getNotes() {
        return this.notes;
    }

    /**
     * 设置Notes。
     *
     * @param notes 参数 notes。
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * 是否声明了服务端范围
     *
     * @return 声明了返回 true
     */
    public boolean hasServerRange() {
        return StringUtil.isNotBlank(this.serverMin) || StringUtil.isNotBlank(this.serverMaxExclusive);
    }

    /**
     * 服务端范围文本，形如 {@code 2.6+} 或 {@code 3.6 ~ <9.0}。
     *
     * <p>只用版本号与符号，不含自然语言，可以直接放进任意语言的界面。</p>
     *
     * @return 范围文本，未声明时为空串
     */
    public String serverRange() {
        return DriverTarget.range(this.serverMin, this.serverMaxExclusive);
    }

    /**
     * 拼服务端范围文本。
     *
     * <p>抽成静态方法，供手上只有两个边界字符串的场景复用（例如 JDBC 驱动把范围
     * 声明在驱动级 {@code serverVersionMin} / {@code serverVersionMaxExclusive} 上）。</p>
     *
     * @param serverMin          最低服务端版本（含），可为空
     * @param serverMaxExclusive 最高服务端版本（不含），可为空
     * @return 范围文本，两个边界都为空时为空串
     */
    public static String range(String serverMin, String serverMaxExclusive) {
        boolean hasMin = StringUtil.isNotBlank(serverMin);
        boolean hasMax = StringUtil.isNotBlank(serverMaxExclusive);
        if (hasMin && hasMax) {
            return serverMin.trim() + " ~ <" + serverMaxExclusive.trim();
        }
        if (hasMin) {
            return serverMin.trim() + "+";
        }
        if (hasMax) {
            return "<" + serverMaxExclusive.trim();
        }
        return "";
    }

    /**
     * 判断服务端版本是否落在声明的范围内。
     *
     * <p>只做数字段比较（例如 {@code 8.2.9} 与 {@code 8.2}），服务端自报版本里
     * 的发行后缀（{@code -rc0}、{@code -SNAPSHOT}）不参与比较。</p>
     *
     * @param serverVersion 服务端版本，可为空
     * @return 在范围内返回 true；未声明范围时恒为 true
     */
    public boolean accepts(String serverVersion) {
        if (!this.hasServerRange()) {
            return true;
        }
        int[] actual = DriverTarget.numbers(serverVersion);
        if (actual.length == 0) {
            return true;
        }
        if (StringUtil.isNotBlank(this.serverMin)) {
            int[] min = DriverTarget.numbers(this.serverMin);
            if (min.length > 0 && DriverTarget.compare(actual, min) < 0) {
                return false;
            }
        }
        if (StringUtil.isNotBlank(this.serverMaxExclusive)) {
            int[] max = DriverTarget.numbers(this.serverMaxExclusive);
            if (max.length > 0 && DriverTarget.compare(actual, max) >= 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * 提取版本号里的数字段。
     *
     * @param version 版本字符串
     * @return 数字段，无法识别时为空数组
     */
    private static int[] numbers(String version) {
        if (StringUtil.isBlank(version)) {
            return new int[0];
        }
        String[] parts = version.trim().split("\\.");
        int[] numbers = new int[parts.length];
        int size = 0;
        for (String part : parts) {
            int value = 0;
            int digits = 0;
            for (int i = 0; i < part.length(); i++) {
                char ch = part.charAt(i);
                if (ch < '0' || ch > '9') {
                    break;
                }
                value = value * 10 + (ch - '0');
                digits++;
            }
            if (digits == 0) {
                break;
            }
            numbers[size++] = value;
        }
        return size == 0 ? new int[0] : java.util.Arrays.copyOf(numbers, size);
    }

    /**
     * 按数字段逐位比较，缺位按 0 处理。
     *
     * @param left  左值
     * @param right 右值
     * @return 左小返回负数，相等 0，左大正数
     */
    private static int compare(int[] left, int[] right) {
        int size = Math.max(left.length, right.length);
        for (int i = 0; i < size; i++) {
            int l = i < left.length ? left[i] : 0;
            int r = i < right.length ? right[i] : 0;
            if (l != r) {
                return Integer.compare(l, r);
            }
        }
        return 0;
    }

    @Override
    public String toString() {
        return this.serverRange();
    }
}
