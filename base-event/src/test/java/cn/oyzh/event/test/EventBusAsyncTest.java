package cn.oyzh.event.test;

import cn.oyzh.event.EventBus;
import cn.oyzh.event.EventConfig;
import cn.oyzh.event.EventListener;
import cn.oyzh.event.EventSubscribe;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 事件总线异步路径回归测试
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class EventBusAsyncTest {

    /**
     * 异步事件负载
     */
    public static class AsyncPayload {
        private final String value;

        public AsyncPayload(String value) {
            this.value = value;
        }

        public String getValue() {
            return this.value;
        }
    }

    /**
     * 测试监听器
     */
    public static class AsyncListener implements EventListener {
        private final CountDownLatch latch;
        private final AtomicReference<String> received = new AtomicReference<>();
        private final AtomicReference<Thread> thread = new AtomicReference<>();

        public AsyncListener(CountDownLatch latch) {
            this.latch = latch;
        }

        @EventSubscribe
        public void onAsync(AsyncPayload payload) {
            this.thread.set(Thread.currentThread());
            this.received.set(payload.getValue());
            this.latch.countDown();
        }
    }

    @Test
    public void asyncPostRunsOnBackgroundThread() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AsyncListener listener = new AsyncListener(latch);
        EventBus bus = new EventBus();
        bus.register(listener);

        Thread caller = Thread.currentThread();
        bus.post(new AsyncPayload("hello"), EventConfig.ASYNC, null);

        assertTrue("async post must deliver the event", latch.await(5, TimeUnit.SECONDS));
        assertEquals("hello", listener.received.get());
        assertTrue("async post must not run on the caller thread", listener.thread.get() != caller);
    }
}
