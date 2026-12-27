package cn.oyzh.common.util;

import cn.oyzh.common.log.JulLog;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * md5工具类
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class MD5Util {

    /**
     * 私有构造，禁止实例化
     */
    private MD5Util() {
    }

    /**
     * md5并转十六进制
     *
     * @param input 内容
     * @return md5后的十六进制值
     */
    public static String md5Hex(String input) {
        if (input != null) {
            try {
                // 创建MD5 MessageDigest 实例
                MessageDigest md = MessageDigest.getInstance("MD5");
                // 使用指定的字节更新摘要
                md.update(input.getBytes());
                // 获取密文
                byte[] digest = md.digest();
                // 将密文转换为十六进制的字符串形式
                StringBuilder sb = new StringBuilder();
                for (byte b : digest) {
                    sb.append(String.format(Locale.ROOT, "%02x", b));
                }
                return sb.toString().toLowerCase(Locale.ROOT);
            } catch (NoSuchAlgorithmException ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        return null;
    }
}
