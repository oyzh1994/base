package cn.oyzh.common.util;

import cn.oyzh.common.exception.InvalidParamException;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 竞争器
 *
 * @author oyzh
 * @since 2025-06-25
 */
public class Competitor {

    /**
     * 允许的最大竞争数量
     */
    private final int max;

    /**
     * 竞争对象列表
     */
    private final List<Object> list;

    /**
     * 构造竞争器，最大竞争数量为1
     */
    public Competitor() {
        this(1);
    }

    /**
     * 构造竞争器
     *
     * @param max 允许的最大竞争数量
     */
    public Competitor(int max) {
        if (max <= 0) {
            throw new InvalidParamException("max");
        }
        this.max = max;
        this.list = new CopyOnWriteArrayList<>();
    }

    /**
     * 尝试锁定
     *
     * @param obj 锁定对象
     * @return 成功锁定返回 true，等待中被中断返回 false
     */
    public boolean tryLock(Object obj) {
        synchronized (this.list) {
            while (this.list.size() >= this.max) {
                try {
                    this.list.wait(5);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
            this.list.add(obj);
        }
        return true;
    }

    /**
     * 释放
     *
     * @param obj 锁定对象
     * @return 结果
     */
    public boolean release(Object obj) {
        synchronized (this.list) {
            if (this.list.remove(obj)) {
                this.list.notifyAll();
                return true;
            }
            return false;
        }
    }
}
