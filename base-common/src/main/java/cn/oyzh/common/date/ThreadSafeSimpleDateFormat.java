package cn.oyzh.common.date;

import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * 线程安全的 {@link SimpleDateFormat}。
 *
 * <p>对格式化、解析、克隆以及常用时区/宽松模式访问加锁，使全局共享的格式化常量
 * 在多线程下不会因内部 Calendar/NumberFormat 状态被并发修改而输出错乱。
 * 仍不建议调用方通过 getCalendar()/getNumberFormat() 返回的可变对象直接修改状态。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class ThreadSafeSimpleDateFormat extends SimpleDateFormat {

    public ThreadSafeSimpleDateFormat(String pattern) {
        super(pattern);
    }

    @Override
    public synchronized StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        return super.format(date, toAppendTo, fieldPosition);
    }

    @Override
    public synchronized Date parse(String source, ParsePosition pos) {
        return super.parse(source, pos);
    }

    @Override
    public synchronized Object clone() {
        return super.clone();
    }

    @Override
    public synchronized void setTimeZone(TimeZone value) {
        super.setTimeZone(value);
    }

    @Override
    public synchronized TimeZone getTimeZone() {
        return super.getTimeZone();
    }

    @Override
    public synchronized void setLenient(boolean lenient) {
        super.setLenient(lenient);
    }

    @Override
    public synchronized boolean isLenient() {
        return super.isLenient();
    }
}
