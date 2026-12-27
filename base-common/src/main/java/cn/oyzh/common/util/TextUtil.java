package cn.oyzh.common.util;

import cn.oyzh.common.json.JSONUtil;

import cn.oyzh.common.log.JulLog;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文本工具类
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class TextUtil {

    /**
     * 私有构造，禁止实例化
     */
    private TextUtil() {
    }

    //    /**
    //     * 搜索索引
    //     *
    //     * @param text        文字
    //     * @param word        词汇
    //     * @param formIndex   开始位置
    //     * @param compareCase 是否比较大小写
    //     * @param fullMatch   是否全文匹配
    //     * @return 索引位置
    //     */
    //    @Deprecated
    //    public static int findIndex(String text, String word, Integer formIndex, boolean compareCase, boolean fullMatch) {
    //        if (text == null || word == null) {
    //            return -1;
    //        }
    //        if (text.length() < word.length()) {
    //            return -1;
    //        }
    //        if (!compareCase) {
    //            text = text.toLowerCase();
    //            word = word.toLowerCase();
    //        }
    //        // 全文匹配
    //        if (fullMatch) {
    //            if (text.equals(word)) {
    //                return 0;
    //            }
    //            return -1;
    //        }
    //        // 搜索索引
    //        int start;
    //        if (formIndex == null) {
    //            start = text.indexOf(word);
    //        } else {
    //            start = text.indexOf(word, formIndex);
    //        }
    //        return start;
    //    }

    /**
     * 搜索索引，正则模式
     *
     * @param text        文字
     * @param word        词汇
     * @param formIndex   开始位置
     * @param compareCase 是否比较大小写
     * @param wholeWord   是否全字匹配
     * @param regex       是否正则匹配
     * @return 索引位置
     */
    public static MatchText findText(String text, String word, Integer formIndex, boolean compareCase, boolean wholeWord, boolean regex) {
        if (text == null || word == null) {
            return MatchText.INVALID;
        }
        if (text.isEmpty() || word.isEmpty()) {
            return MatchText.INVALID;
        }
        if (text.length() < word.length()) {
            return MatchText.NOT_FOUND;
        }
        Pattern pattern = RegexUtil.createSearchPattern(word, compareCase, wholeWord, regex);
        Matcher matcher = pattern.matcher(text);
        if (formIndex != null) {
            matcher.region(formIndex, text.length());
        }
        if (matcher.find()) {
            return new MatchText(matcher.start(), matcher.group());
        }
        return MatchText.NOT_FOUND;
    }

    /**
     * 文本匹配结果
     *
     * @param index 匹配内容在原文中的起始索引
     * @param text  匹配到的文本
     */
    public record MatchText(int index, String text) {

        /**
         * 无效匹配（参数非法）
         */
        public static final MatchText INVALID = new MatchText(-2, null);

        /**
         * 未匹配到内容
         */
        public static final MatchText NOT_FOUND = new MatchText(-1, null);
    }

    /**
     * 更换内容字符集
     *
     * @param bytes         内容
     * @param fromCharset   原始字符集
     * @param targetCharset 目标字符集
     * @return 处理字符集后的内容
     */
    public static byte[] changeCharset(byte[] bytes, String fromCharset, String targetCharset) {
        if (ArrayUtil.isEmpty(bytes) || StringUtil.equalsIgnoreCase(fromCharset, targetCharset)) {
            return bytes;
        }
        if (fromCharset == null) {
            fromCharset = Charset.defaultCharset().name();
        }
        if (targetCharset == null) {
            targetCharset = Charset.defaultCharset().name();
        }
        // 转换字符集
        return new String(bytes, getCharset(fromCharset)).getBytes(getCharset(targetCharset));
    }

    /**
     * 更换内容字符集
     *
     * @param bytes         内容
     * @param fromCharset   原始字符集
     * @param targetCharset 目标字符集
     * @return 处理字符集后的内容
     */
    public static byte[] changeCharset(byte[] bytes, Charset fromCharset, Charset targetCharset) {
        if (ArrayUtil.isEmpty(bytes) || fromCharset == targetCharset) {
            return bytes;
        }
        if (fromCharset == null) {
            fromCharset = Charset.defaultCharset();
        }
        if (targetCharset == null) {
            targetCharset = Charset.defaultCharset();
        }
        // 转换字符集
        return new String(bytes, fromCharset).getBytes(targetCharset);
    }

    /**
     * 更换内容字符集
     *
     * @param str           内容
     * @param fromCharset   原始字符集
     * @param targetCharset 目标字符集
     * @return 处理字符集后的内容
     */
    public static String changeCharset(String str, Charset fromCharset, Charset targetCharset) {
        return changeCharset(str, fromCharset.displayName(), targetCharset.displayName());
    }

    /**
     * 更换内容字符集
     *
     * @param str           内容
     * @param fromCharset   原始字符集
     * @param targetCharset 目标字符集
     * @return 处理字符集后的内容
     */
    public static String changeCharset(String str, String fromCharset, String targetCharset) {
        if (StringUtil.isEmpty(str) || Objects.equals(fromCharset, targetCharset)) {
            return str;
        }
        // 转换字符集
        try {
            return new String(str.getBytes(fromCharset), targetCharset);
        } catch (UnsupportedEncodingException e) {
            JulLog.error("Exception caught", e);
        }
        return str;
    }

    /**
     * 更换内容字符集，并转为byte
     *
     * @param str           内容
     * @param fromCharset   原始字符集
     * @param targetCharset 目标字符集
     * @return 处理字符集后的内容
     */
    public static byte[] changeCharsetToBytes(String str, String fromCharset, String targetCharset) {
        str = changeCharset(str, fromCharset, targetCharset);
        return str == null ? null : str.getBytes();
    }

    /**
     * 获取字符集
     *
     * @param name 字符名称
     * @return 字符集
     */
    public static Charset getCharset(String name) {
        if (StringUtil.isEmpty(name) || Objects.equals("跟随系统", name)) {
            return Charset.defaultCharset();
        }
        try {
            return Charset.forName(name);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return Charset.defaultCharset();
    }

    /**
     * 格式美化
     *
     * @param list          字符串列表
     * @param lineItemLimit 单行内容个数限制
     * @param spacing       列之间的额外空格间距
     * @return 美化后的字符
     */
    public static String beautifyFormat(Collection<String> list, int lineItemLimit, int spacing) {
        if (list == null || lineItemLimit <= 0) {
            return "";
        }
        List<List<String>> lists = CollectionUtil.split(list, lineItemLimit);
        // 记录单行的最大字符宽
        Map<Integer, Integer> lenMap = new HashMap<>();
        for (List<String> subList : lists) {
            for (int i = 0; i < subList.size(); i++) {
                String str = subList.get(i);
                Integer maxLen = lenMap.get(i);
                int strLen = getDisplayLen(str);
                if (maxLen == null || strLen > maxLen) {
                    lenMap.put(i, strLen);
                }
            }
        }

        // 拼接字符
        StringBuilder builder = new StringBuilder();
        for (List<String> strings : lists) {
            for (int i = 0; i < strings.size(); i++) {
                String str = strings.get(i);
                builder.append(str);
                int maxLen = lenMap.get(i);
                int strLen = getDisplayLen(str);
                // 末列无需补齐，避免行尾空格
                if (i < strings.size() - 1) {
                    builder.repeat(" ", maxLen - strLen);
                    if (spacing > 0) {
                        builder.repeat(" ", spacing);
                    }
                }
            }
            builder.append("\n");
        }
        return builder.toString();
    }

    /**
     * 获取字符显示长度
     *
     * @param str 字符长
     * @return 显示长度
     */
    public static int getDisplayLen(String str) {
        if (StringUtil.isEmpty(str)) {
            return 0;
        }
        int displayLen = 0;
        for (int offset = 0; offset < str.length(); ) {
            int cp = str.codePointAt(offset);
            offset += Character.charCount(cp);
            int type = Character.getType(cp);
            // 组合标记不占额外显示宽度（如 e + 重音符）
            if (type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK || type == Character.ENCLOSING_MARK) {
                continue;
            }
            // CJK 与补充平面字符在终端通常占两列
            if (Character.UnicodeScript.of(cp) == Character.UnicodeScript.HAN || cp > Character.MAX_VALUE) {
                displayLen += 2;
            } else {
                displayLen++;
            }
        }
        return displayLen;
    }

    /**
     * 是否中文字符
     *
     * @param c 字符
     * @return 结果
     */
    public static boolean isChinese(char c) {
        Character.UnicodeScript sc = Character.UnicodeScript.of(c);
        return sc == Character.UnicodeScript.HAN;
    }

    //    /**
    //     * 获取json数据
    //     *
    //     * @return json数据
    //     */
    //    public static String getJsonData(Object rawData) {
    //        if (rawData == null) {
    //            return null;
    //        }
    //        String data = null;
    //        try {
    //            if (rawData instanceof byte[] bytes) {
    //                data = new String(bytes);
    //            }
    //            // if (rawData instanceof Byte[] bytes) {
    //            //     byte[] bytes1 = new byte[bytes.length];
    //            //     for (int i = 0; i < bytes1.length; i++) {
    //            //         bytes1[i] = bytes[i];
    //            //     }
    //            //     data = new String(bytes1);
    //            // }
    //            if (rawData instanceof CharSequence sequence) {
    //                data = sequence.toString();
    //            }
    //            if (data == null) {
    //                return null;
    //            }
    //            if (!data.contains("{") && !data.contains("[")) {
    //                return data;
    //            }
    //            return JSONUtil.toPretty(data);
    //        } catch (Exception ex) {
    //            ex.printStackTrace();
    //        }
    //        return data;
    //    }
    //
    //    /**
    //     * 获取xml数据
    //     *
    //     * @return xml数据
    //     */
    //    public static String getXmlData(Object rawData) {
    //        if (rawData instanceof byte[] bytes) {
    //            return new String(bytes);
    //        }
    //        if (rawData instanceof CharSequence sequence) {
    //            return sequence.toString();
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取html数据
    //     *
    //     * @return html数据
    //     */
    //    public static String getHtmlData(Object rawData) {
    //        if (rawData instanceof byte[] bytes) {
    //            return new String(bytes);
    //        }
    //        if (rawData instanceof CharSequence sequence) {
    //            return sequence.toString();
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取yaml数据
    //     *
    //     * @return yaml数据
    //     */
    //    public static String getYamlData(Object rawData) {
    //        if (rawData instanceof byte[] bytes) {
    //            return new String(bytes);
    //        }
    //        if (rawData instanceof CharSequence sequence) {
    //            return sequence.toString();
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取css数据
    //     *
    //     * @return css数据
    //     */
    //    public static String getCssData(Object rawData) {
    //        if (rawData instanceof byte[] bytes) {
    //            return new String(bytes);
    //        }
    //        if (rawData instanceof CharSequence sequence) {
    //            return sequence.toString();
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取properties数据
    //     *
    //     * @return properties数据
    //     */
    //    public static String getPropertiesData(Object rawData) {
    //        if (rawData instanceof byte[] bytes) {
    //            return new String(bytes);
    //        }
    //        if (rawData instanceof CharSequence sequence) {
    //            return sequence.toString();
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取二进制数据
    //     *
    //     * @return 二进制数据
    //     */
    //    public static String getBinaryData(Object rawData) {
    //        if (rawData instanceof byte[] bytes) {
    //            return StringUtil.toBinary(bytes);
    //        }
    //        if (rawData instanceof CharSequence sequence) {
    //            return StringUtil.toBinary(sequence.toString());
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取十六进制数据
    //     *
    //     * @return 十六进制数据
    //     */
    //    public static String getHexData(Object rawData) {
    //        if (rawData instanceof CharSequence sequence) {
    //            return HexUtil.bytesToHex(sequence.toString().getBytes(), false);
    //        }
    //        if (rawData instanceof byte[] bytes) {
    //            return HexUtil.bytesToHex(bytes, false);
    //        }
    //        return "";
    //    }
    //
    //    /**
    //     * 获取字符串数据
    //     *
    //     * @return 十字符串数据
    //     */
    //    public static String getStringData(Object rawData) {
    //        if (rawData instanceof CharSequence sequence) {
    //            return sequence.toString();
    //        }
    //        if (rawData instanceof byte[] bytes) {
    //            return new String(bytes);
    //        }
    //        return "";
    //    }

    /**
     * byte转bit字符串
     *
     * @param bytes 数据
     * @return bit字符串
     */
    public static String byteToBitStr(byte[] bytes) {
        if (ArrayUtil.isEmpty(bytes)) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (byte aByte : bytes) {
            builder.append(byteToBitStr(aByte));
        }
        return builder.toString();
    }

    /**
     * byte转bit字符串
     *
     * @param b 数据
     * @return bit字符串
     */
    public static String byteToBitStr(byte b) {
        StringBuilder builder = new StringBuilder();
        // 将字节与0xFF进行按位与运算，保留最低8位
        int bitValue = b & 0xFF;
        for (int i = 7; i >= 0; i--) {
            builder.append((bitValue & (1 << i)) != 0 ? "1" : "0");
        }
        return builder.toString();
    }

    /**
     * bit字符串转byte
     *
     * @param bitStr bit字符串
     * @return byte数组
     */
    public static byte[] bitStrToByte(String bitStr) {
        if (StringUtil.isEmpty(bitStr)) {
            return null;
        }
        String[] bits = StringUtil.split(bitStr, 8);
        byte[] bytes = new byte[bits.length];
        int i = 0;
        for (String bit : bits) {
            if (bit == null) {
                continue;
            }
            // 将二进制字符串转换为十进制整数
            int decimalValue = Integer.parseInt(bit, 2);
            // 将十进制整数转换为字节
            byte byteValue = Byte.parseByte(String.valueOf(decimalValue));
            bytes[i++] = byteValue;
        }
        return bytes;
    }

    /**
     * 转义显示不可见字符
     *
     * @param str 字符串
     * @return 转义后的字符串
     */
    public static String escape(String str) {
        return escape(str, null);
    }

    /**
     * 转义显示不可见字符
     *
     * @param str  字符串
     * @param func 处理函数
     * @return 转义后的字符串
     */
    public static String escape(String str, Function<Character, String> func) {
        if (StringUtil.isEmpty(str)) {
            return str;
        }
        final int len = str.length();
        final StringBuilder builder = new StringBuilder(len);
        char c;
        Character lastChar = null;
        for (int i = 0; i < len; i++) {
            c = str.charAt(i);
            String c1 = func == null ? null : func.apply(c);
            if (c1 != null) {

            } else if (c == '"') {
                if (lastChar == null || lastChar != '\\') {
                    c1 = "\\\"";
                }
            } else if (c == '\n') {
                if (lastChar == null || lastChar != '\\') {
                    c1 = "\\n";
                }
            } else if (c == '\b') {
                if (lastChar == null || lastChar != '\\') {
                    c1 = "\\b";
                }
            } else if (c == '\t') {
                if (lastChar == null || lastChar != '\\') {
                    c1 = "\\t";
                }
            } else if (c == '\f') {
                if (lastChar == null || lastChar != '\\') {
                    c1 = "\\f";
                }
            } else if (c == '\r') {
                if (lastChar == null || lastChar != '\\') {
                    c1 = "\\r";
                }
            } else if (c == 'u') {
                if (lastChar != null && lastChar == '\\') {
                    c1 = "\\u";
                }
            }
            if (c1 == null) {
                builder.append(c);
            } else {
                builder.append(c1);
            }
            lastChar = c;
        }
        return builder.toString();
    }

    /**
     * 反转义字符串中的常见转义字符。
     *
     * <p>支持引号、反斜杠、斜杠、退格、换页、换行、回车、制表符以及 Unicode 转义；
     * 不完整或无法识别的转义序列保持原样。</p>
     *
     * @param str 字符串
     * @return 反转义后的字符串
     */
    public static String unescape(String str) {
        if (str == null || str.indexOf('\\') < 0) {
            return str;
        }
        StringBuilder builder = new StringBuilder(str.length());
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c != '\\' || i + 1 >= str.length()) {
                builder.append(c);
                continue;
            }
            char next = str.charAt(++i);
            switch (next) {
                case '"' -> builder.append('"');
                case '\\' -> builder.append('\\');
                case '/' -> builder.append('/');
                case 'b' -> builder.append('\b');
                case 'f' -> builder.append('\f');
                case 'n' -> builder.append('\n');
                case 'r' -> builder.append('\r');
                case 't' -> builder.append('\t');
                case 'u' -> {
                    boolean parsed = false;
                    if (i + 4 < str.length()) {
                        int code = 0;
                        boolean valid = true;
                        for (int j = 1; j <= 4; j++) {
                            int digit = Character.digit(str.charAt(i + j), 16);
                            if (digit < 0) {
                                valid = false;
                                break;
                            }
                            code = (code << 4) + digit;
                        }
                        if (valid) {
                            builder.append((char) code);
                            i += 4;
                            parsed = true;
                        }
                    }
                    if (!parsed) {
                        builder.append('\\').append(next);
                    }
                }
                default -> builder.append('\\').append(next);
            }
        }
        return builder.toString();
    }

    //    /**
    //     * 将字节数组转换为十六进制字符串
    //     *
    //     * @param bytes 字节数组
    //     * @return 十六进制字符串
    //     */
    //    public static String bytesToHexStr(byte[] bytes) {
    //        return bytesToHexStr(bytes, true);
    //    }
    //
    //    /**
    //     * 将字节数组转换为十六进制字符串
    //     *
    //     * @param bytes       字节数组
    //     * @param toUpperCase 大写形式
    //     * @return 十六进制字符串
    //     */
    //    public static String bytesToHexStr(byte[] bytes, boolean toUpperCase) {
    //        StringBuilder hexString = new StringBuilder();
    //        // 将每个字节转换为两位的十六进制字符串，并拼接到结果中
    //        for (byte b : bytes) {
    //            hexString.append(String.format("%02X", b));
    //        }
    //        if (toUpperCase) {
    //            return hexString.toString().toUpperCase();
    //        }
    //        return hexString.toString();
    //    }

    //    /**
    //     * 将十六进制转换为字符串字节数组
    //     *
    //     * @param s 十六进制字符串
    //     * @return 字节数组
    //     */
    //    public static byte[] hexStrToBytes(String s) {
    //        int len = s.length();
    //        byte[] data = new byte[len / 2];
    //        for (int i = 0; i < len; i += 2) {
    //            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
    //                    + Character.digit(s.charAt(i + 1), 16));
    //        }
    //        return data;
    //    }

    /**
     * 是否xml字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isXmlStr(String str) {
        return StringUtil.containsIgnoreCase(str, "<?xml") && StringUtil.contains(str, "<") && StringUtil.contains(str, "</");
    }

    /**
     * 是否html字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isHtmlStr(String str) {
        return StringUtil.containsIgnoreCase(str, "<html>") && StringUtil.containsIgnoreCase(str, "</html>");
    }

    /**
     * 是否css字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isCssStr(String str) {
        return StringUtil.contains(str, " {") && StringUtil.contains(str, ":") && StringUtil.contains(str, ";");
    }

    /**
     * 是否properties字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isPropertiesStr(String str) {
        return StringUtil.contains(str, "=");
    }

    /**
     * 是否yaml字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isYamlStr(String str) {
        return StringUtil.contains(str, ":");
    }

    /**
     * 是否python字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isPythonStr(String str) {
        return StringUtil.startWith(str, "#!/usr/bin/python");
    }

    /**
     * 是否二进制字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isBinaryStr(String str) {
        if (StringUtil.isEmpty(str)) {
            return false;
        }
        // 二进制内容转为字符串后通常包含 NUL、解码替换符或其他不可见控制字符。
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '\0' || c == '\uFFFD'
                    || (c < 0x20 && c != '\t' && c != '\n' && c != '\r' && c != '\f')) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否json字符串
     *
     * @param json json字符串
     * @return 结果
     */
    public static boolean isJsonStr(String json) {
        boolean isJson = StringUtil.contains(json, "{") && StringUtil.contains(json, "}")
                && StringUtil.contains(json, ":") && StringUtil.contains(json, "\"");

        if (!isJson) {
            isJson = StringUtil.contains(json, "[") && StringUtil.contains(json, "]")
                    && StringUtil.contains(json, ":") && StringUtil.contains(json, "\"");
        }
        if (isJson && StringUtil.startWithAny(json.trim(), "{", "[") && StringUtil.endWithAny(json.trim(), "}", "]")) {
            isJson = JSONUtil.isJson(json);
        } else {
            isJson = false;
        }
        return isJson;
    }

    /**
     * 是否十六进制字符串
     *
     * @param str 字符串
     * @return 结果
     */
    public static boolean isHexStr(String str) {
        if (str != null && !str.isBlank()) {
            Pattern pattern = Pattern.compile("[0-9a-fA-F]+$");
            Matcher matcher = pattern.matcher(str);
            return matcher.matches();
        }
        return false;
    }

    /**
     * 检测数据类型
     * 1 json
     * 2 二进制
     * 3 xml
     * 4 html
     * 5 字符串
     * 6 其他
     * 7 css
     * 8 properties
     * 9 yaml
     * 10 python
     *
     * @param rawData 原始数据
     * @return 类型编码
     */
    public static byte detectType(Object rawData) {
        if (rawData instanceof byte[] arr) {
            String text = decodeTextBytes(arr);
            if (text == null) {
                return 2;
            }
            rawData = text;
        }
        if (rawData instanceof String str) {
            if (isJsonStr(str)) {
                return 1;
            }
            if (isBinaryStr(str)) {
                return 2;
            }
            if (isXmlStr(str)) {
                return 3;
            }
            if (isHtmlStr(str)) {
                return 4;
            }
            if (isPythonStr(str)) {
                return 10;
            }
            if (isCssStr(str)) {
                return 7;
            }
            if (isPropertiesStr(str)) {
                return 8;
            }
            if (isYamlStr(str)) {
                return 9;
            }
            return 5;
        }
        return 6;
    }

    /**
     * 按 UTF-8（兼容 GB18030）严格解码字节数组，避免依赖平台默认字符集。
     * UTF-8 BOM 会被跳过；所有编码均无法解码时返回null。
     *
     * @param bytes 原始字节
     * @return 解码后的文本，解码失败返回null
     */
    private static String decodeTextBytes(byte[] bytes) {
        if (ArrayUtil.isEmpty(bytes)) {
            return "";
        }
        int offset = 0;
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            offset = 3;
        }
        String utf8 = decodeStrict(StandardCharsets.UTF_8, bytes, offset, bytes.length - offset);
        if (utf8 != null) {
            return utf8;
        }
        // 兼容中文环境常见的 GBK/GB18030 编码资源
        Charset gb18030 = Charset.forName("GB18030");
        return decodeStrict(gb18030, bytes, 0, bytes.length);
    }

    /**
     * 使用指定字符集严格解码，遇到非法字节序列返回null。
     */
    private static String decodeStrict(Charset charset, byte[] bytes, int offset, int length) {
        CharsetDecoder decoder = charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes, offset, length)).toString();
        } catch (CharacterCodingException ex) {
            return null;
        }
    }

    /**
     * 获取最后一行
     *
     * @param content 内容
     * @return 结果
     */
    public static String getLastLine(String content) {
        return getLastLine(content, System.lineSeparator());
    }

    /**
     * 获取最后一行
     *
     * @param content       内容
     * @param lineSeparator 行分隔符
     * @return 结果
     */
    public static String getLastLine(String content, String lineSeparator) {
        int lastNewline = content.lastIndexOf(lineSeparator);
        return lastNewline >= 0 ? content.substring(lastNewline + lineSeparator.length()) : content;
    }

    /**
     * 计算相近度
     *
     * @param str  内容
     * @param text 文本
     * @return 结果
     */
    public static double clacCorr(String str, String text) {
        double corr = 0.0;
        if (StringUtil.equals(str, text)) {
            corr = 2.0;
        } else if (StringUtil.containsIgnoreCase(str, text) || StringUtil.containsIgnoreCase(text, str)) {
            corr = StringUtil.similarity(str.toUpperCase(Locale.ROOT), text.toUpperCase(Locale.ROOT));
            if (StringUtil.startWith(str, text) || StringUtil.startWith(text, str)) {
                corr += 0.40;
            } else if (StringUtil.startWithIgnoreCase(str, text) || StringUtil.startWithIgnoreCase(text, str)) {
                corr += 0.35;
            } else if (StringUtil.contains(str, text) || StringUtil.contains(text, str)) {
                corr += 0.25;
            } else if (StringUtil.containsIgnoreCase(str, text) || StringUtil.contains(text, str)) {
                corr += 0.20;
            }
            if (StringUtil.endsWith(str, text) || StringUtil.endsWith(text, str)) {
                corr += 0.15;
            } else if (StringUtil.endWithIgnoreCase(str, text) || StringUtil.endWithIgnoreCase(text, str)) {
                corr += 0.10;
            }
        }
        return corr;
    }

    /**
     * 转换为单行内容
     *
     * @param text 内容
     * @return 结果
     */
    public static String toSingleLine(String text) {
        if (StringUtil.isEmpty(text)) {
            return text;
        }
        return text.replaceAll("\\s+", " ");
    }

    /**
     * 格式美化
     *
     * @param list 字符串列表
     * @return 美化后的字符
     */
    public static String format(Collection<String> list) {
        if (list == null) {
            return "";
        }
        return StringUtil.join(System.lineSeparator(), list);

    }
}
