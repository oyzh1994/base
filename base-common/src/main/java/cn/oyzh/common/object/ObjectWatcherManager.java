package cn.oyzh.common.object;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.common.util.StringUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 对象观察者管理器，负责注册观察者并检测对象是否被回收
 *
 * @author oyzh
 * @since 2026-05-15
 */
public class ObjectWatcherManager {

    /**
     * 禁用对象观察者的系统属性名
     */
    public static String WATCHER_DISABLE = "OBJECT_WATCHER_DISABLE";

    /**
     * 已注册的观察者列表
     */
    private static final List<ObjectWatcher> WATCHERS = new ArrayList<>();

    /**
     * 当前观察循环线程。
     */
    private static Thread watchThread;

    /**
     * 观察循环代次；启停后旧循环自行退出，避免并存多个循环。
     */
    private static volatile long generation;

    /**
     * 初始化任务
     */
    private static void init() {
        if (ObjectWatcherManager.isDisabled()) {
            JulLog.warn("Object watcher is disabled.");
            return;
        }
        synchronized (WATCHERS) {
            long next = ++generation;
            JulLog.info("Object watcher is enabled.");
            watchThread = ThreadUtil.startVirtual(() -> doWatch(next));
        }
    }

    /**
     * 执行观察
     *
     * @param loopGeneration 当前循环代次
     */
    private static void doWatch(long loopGeneration) {
        try {
            while (ObjectWatcherManager.isEnabled() && loopGeneration == generation) {
                try {
                    synchronized (WATCHERS) {
                        // 空的观察者
                        List<ObjectWatcher> emptyWatchers = null;
                        for (ObjectWatcher watcher : WATCHERS) {
                            if (watcher.doClear()) {
                                if (emptyWatchers == null) {
                                    emptyWatchers = new ArrayList<>();
                                }
                                emptyWatchers.add(watcher);
                            } else {
                                JulLog.trace("watcher={}", watcher.getObject());
                            }
                        }
                        // 执行移除
                        if (emptyWatchers != null) {
                            WATCHERS.removeAll(emptyWatchers);
                        }
                        if (!WATCHERS.isEmpty()) {
                            System.gc();
                            JulLog.trace("watchers.size={}", WATCHERS.size());
                        }
                    }
                    ThreadUtil.sleep(3_000);
                } catch (Throwable ex) {
                    JulLog.error("Exception caught", ex);
                }
            }
        } finally {
            synchronized (WATCHERS) {
                if (loopGeneration == generation && watchThread == Thread.currentThread()) {
                    watchThread = null;
                }
            }
        }
    }

    /**
     * 推送观察者
     *
     * @param watcher 观察者
     */
    public static void push(ObjectWatcher watcher) {
        if (watcher != null) {
            synchronized (WATCHERS) {
                JulLog.info("add watcher={}", watcher.getObject());
                if (!WATCHERS.contains(watcher)) {
                    WATCHERS.add(watcher);
                }
            }
        }
    }

    /**
     * 观察对象
     *
     * @param object 对象
     * @return 对象观察者
     */
    public static ObjectWatcher watch(Object object) {
        return watch(object, null);
    }

    /**
     * 观察对象
     *
     * @param object 对象
     * @param name   观察者名称，可为空
     * @return 对象观察者，对象为空或观察者被禁用时返回null
     */
    public static ObjectWatcher watch(Object object, String name) {
        if (ObjectWatcherManager.isEnabled() && object != null) {
            synchronized (WATCHERS) {
                for (ObjectWatcher watcher : WATCHERS) {
                    if (watcher.getObject() == object) {
                        return watcher;
                    }
                }
                ObjectWatcher watcher = new ObjectWatcher(object, name);
                WATCHERS.add(watcher);
                return watcher;
            }
        }
        return null;
    }

    /**
     * 禁用
     */
    public static void disable() {
        System.setProperty(WATCHER_DISABLE, "1");
    }

    /**
     * 启用
     */
    public static void enable() {
        System.clearProperty(WATCHER_DISABLE);
        init();
    }

    /**
     * 是否禁用
     *
     * @return 结果
     */
    public static boolean isDisabled() {
        String str = System.getProperty(WATCHER_DISABLE);
        return StringUtil.equals(str, "1");
    }

    /**
     * 是否启用
     *
     * @return 结果
     */
    public static boolean isEnabled() {
        return !isDisabled();
    }
}
