package cn.oyzh.common;

import cn.oyzh.common.date.ThreadSafeSimpleDateFormat;

import java.text.SimpleDateFormat;

/**
 * 常量对象
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class Const {

    /**
     * 全局通用日期格式化对象（格式：yyyy-MM-dd）
     */
    public final static SimpleDateFormat DATE_FORMAT = new ThreadSafeSimpleDateFormat("yyyy-MM-dd");

    /**
     * 全局通用日期时间格式化对象（格式：yyyy-MM-dd HH:mm:ss.SSS）
     */
    public final static SimpleDateFormat DATE_TIME_FORMAT = new ThreadSafeSimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

    /**
     * 全局通用时间格式化对象（格式：HH:mm:ss.SSS）
     */
    public final static SimpleDateFormat TIME_FORMAT = new ThreadSafeSimpleDateFormat("HH:mm:ss.SSS");

}
