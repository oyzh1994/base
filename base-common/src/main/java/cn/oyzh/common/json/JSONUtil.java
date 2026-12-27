package cn.oyzh.common.json;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONValidator;
import com.alibaba.fastjson2.JSONWriter;

import java.util.Collections;
import java.util.List;

/**
 * json工具类
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class JSONUtil {
    /**
     * 私有构造，禁止实例化
     */
    private JSONUtil() {
    }

    /**
     * 美化
     *
     * @param obj 对象
     * @return json美化字符串
     */
    public static String toPretty(Object obj) {
        if (obj != null) {
            try {
                return JSON.toJSONString(obj, JSONWriter.Feature.PrettyFormat);
            } catch (Exception ignored) {
                // 无法按 JSON 序列化的对象保持原值由调用方处理，不向控制台打印堆栈
            }
        }
        return null;
    }

    /**
     * 美化
     *
     * @param str json字符串
     * @return json美化字符串
     */
    public static String toPretty(String str) {
        if (str != null) {
            try {
                Object json = JSON.parse(str);
                return JSON.toJSONString(json, JSONWriter.Feature.PrettyFormat);
            } catch (Exception ignored) {
                // 非 JSON 文本（如字符类型/历史遗留的非法内容）直接按原文返回，不刷错误堆栈
            }
        }
        return str;
    }

    /**
     // * 取消美化
     // *
     // * @param str 对象
     // * @return json取消美化字符串
     */
    //public static String unPretty(String str) {
    //    if (str != null) {
    //        StringBuilder builder = new StringBuilder();
    //        char[] chars = str.toCharArray();
    //        for (char aChar : chars) {
    //            if (aChar != '\r' && aChar != '\t' && aChar != '\n') {
    //                builder.append(aChar);
    //            }
    //        }
    //        return builder.toString();
    //    }
    //    return null;
    //}

    /**
     * 压缩
     * <p>
     * 移除字符串外的空白字符（空格、制表符、换行、回车），字符串内的内容原样保留。
     *
     * @param json json字符串
     * @return json压缩字符串
     */
    public static String toCompress(String json) {
        if (StringUtil.isEmpty(json)) {
            return json;
        }
        StringBuilder result = new StringBuilder(json.length());
        boolean inString = false;
        boolean escaping = false;
        // 跳过utf-8 bom
        int start = !json.isEmpty() && json.codePointAt(0) == 0xFEFF ? 1 : 0;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaping) {
                // 当前字符是转义序列的一部分
                result.append(c);
                escaping = false;
                continue;
            }
            if (c == '\\') {
                // 开始转义序列
                result.append(c);
                escaping = true;
                continue;
            }
            if (c == '\"') {
                // 遇到引号
                result.append(c);
                inString = !inString; // 切换字符串状态
                continue;
            }
            if (inString) {
                // 在字符串内，保留所有字符
                result.append(c);
            } else {
                // 在字符串外，去除格式空白
                if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                    result.append(c);
                }
            }
        }
        return result.toString();
    }

    /**
     * 转换为json字符串
     *
     * @param obj 对象
     * @return json字符串
     */
    public static String toJson(Object obj) {
        try {
            return JSON.toJSONString(obj);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    /**
     * 转换为json对象
     *
     * @param obj 对象
     * @return json对象
     */
    public static JSONObject toJsonObject(Object obj) {
        try {
            return JSONObject.from(obj);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    /**
     * 判断是否json字符串
     *
     * @param json json字符串
     * @return 结果
     */
    public static boolean isJson(String json) {
        if (json != null && !json.isBlank() && (json.contains("{") || json.contains("["))) {
            try {
                return JSONValidator.from(json).validate();
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        return false;
    }

    /**
     * 解析为json对象
     *
     * @param json json串
     * @return json对象
     */
    public static JSONObject parseObject(String json) {
        JSONObject object = JSONObject.parseObject(json);
        if (object != null) {
            return new JSONObject(object);
        }
        return new JSONObject();
    }

    /**
     * 解析为json对象
     *
     * @param obj 对象
     * @return json对象
     */
    public static JSONObject parseObject(Object obj) {
        return parseObject(toJson(obj));
    }

    /**
     * 解析为json数组
     *
     * @param json json串
     * @return json数组
     */
    public static JSONArray parseArray(String json) {
        JSONArray array = JSONArray.parseArray(json);
        if (array != null) {
            return new JSONArray(array);
        }
        return new JSONArray();
    }

    /**
     * 解析为bean
     *
     * @param json      json串
     * @param beanClass bean类型
     * @param <T>       对象泛型
     * @return java对象
     */
    public static <T> T toBean(String json, Class<T> beanClass) {
        try {
            JSONObject object = JSONObject.parseObject(json);
            return object.toJavaObject(beanClass);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    /**
     * 解析为bean
     *
     * @param obj       对象
     * @param beanClass bean类型
     * @param <T>       对象泛型
     * @return java对象
     */
    public static <T> T toBean(Object obj, Class<T> beanClass) {
        try {
            JSONObject object = JSONObject.parseObject(toJson(obj));
            return object.toJavaObject(beanClass);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    /**
     * 转换为java对象列表
     *
     * @param json      json字符串
     * @param beanClass bean类型
     * @param <T>       对象泛型
     * @return java对象列表
     */
    public static <T> List<T> toList(String json, Class<T> beanClass) {
        try {
            JSONArray array = JSONArray.parseArray(json);
            return toList(array, beanClass);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return Collections.emptyList();
    }

    /**
     * 转换为java对象列表
     *
     * @param array     json数组
     * @param beanClass bean类型
     * @param <T>       对象泛型
     * @return java对象列表
     */
    public static <T> List<T> toList(JSONArray array, Class<T> beanClass) {
        if (array != null) {
            try {
                return array.toJavaList(beanClass);
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        return Collections.emptyList();
    }

    /**
     * 转换为java对象列表
     *
     * @param object    json对象
     * @param key       数组所在的键
     * @param beanClass bean类型
     * @param <T>       对象泛型
     * @return java对象列表
     */
    public static <T> List<T> toList(JSONObject object, String key, Class<T> beanClass) {
        JSONArray array = object.getJSONArray(key);
        return toList(array, beanClass);
    }
}
