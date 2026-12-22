package jasper.thread.cooperation;

import java.util.concurrent.locks.AbstractQueuedSynchronizer;

/**
 * 【第五阶段 · 线程协作与并发工具】AQS 原理与极简自定义锁。
 *
 * <p>{@link AbstractQueuedSynchronizer}（AQS）是 JUC 的基座，核心是「一个 state + 一条 CLH 双向队列」：
 * <ul>
 *     <li><b>state</b>：{@code volatile int}，由子类定义语义（锁占用、剩余许可、计数等），通过
 *         {@code getState()/setState()/compareAndSetState()} 读写。</li>
 *     <li><b>CLH 队列</b>：竞争失败的线程被包装成 Node 挂在 FIFO 队列中，前驱节点负责唤醒后继，避免惊群。</li>
 *     <li><b>模板方法模式</b>：AQS 封装 {@code acquire()/release()} 的排队、阻塞、唤醒流程，子类只需实现
 *         {@code tryAcquire()/tryRelease()} 等钩子决定「能否获取/释放资源」。</li>
 *     <li><b>两种模式</b>：独占（ReentrantLock）与共享（Semaphore / CountDownLatch）。</li>
 * </ul>
 *
 * <p>本例的 {@link MyLock} 是最简独占锁：state=0 表示未锁，state=1 表示已锁；
 * {@code tryAcquire()} 用 CAS 把 0 改成 1，{@code tryRelease()} 把 state 设回 0；排队与阻塞全部交给 AQS。
 * 它是<b>不可重入</b>的极简教学实现（未记录持有线程），生产环境请用 {@code ReentrantLock}。
 *
 * <p>4 个线程各累加 1000 次到同一个普通 int，最终值应等于期望值，用来验证互斥语义；
 * 运行中还会打印 AQS 的队列长度，直观看到 CLH 队列里排队的线程。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class AqsMyLockDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "AQS 原理与极简自定义锁 MyLock";

    private static final int THREAD_COUNT = 4;
    private static final int INCREMENTS_PER_THREAD = 1_000;
    private static final long OBSERVE_MILLIS = 20L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private static final String WORKER_THREAD_NAME_PREFIX = "aqs-worker-";
    private static final String LABEL_QUEUE_LENGTH = "竞争时 CLH 队列长度";
    private static final String LABEL_HAS_QUEUED = "是否有线程在排队";
    private static final String LABEL_FINAL_VALUE = "最终计数";
    private static final String LABEL_EXPECTED_VALUE = "期望计数";

    private static final String FORMAT_TWO_STRINGS = "%s：%d%n";
    private static final String FORMAT_BOOLEAN = "%s：%b%n";

    private AqsMyLockDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        Counter counter = new Counter();
        Thread[] workers = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            workers[i] = new Thread(() -> {
                for (int n = 0; n < INCREMENTS_PER_THREAD; n++) {
                    counter.increment();
                }
            }, WORKER_THREAD_NAME_PREFIX + i);
            workers[i].start();
        }

        // 在竞争窗口内观察 AQS 队列，能看到等待锁的线程被挂入 CLH 队列
        Thread.sleep(OBSERVE_MILLIS);
        System.out.printf(FORMAT_TWO_STRINGS, LABEL_QUEUE_LENGTH, counter.queueLength());
        System.out.printf(FORMAT_BOOLEAN, LABEL_HAS_QUEUED, counter.hasQueuedThreads());

        for (Thread worker : workers) {
            worker.join(JOIN_TIMEOUT_MILLIS);
        }
        System.out.printf(FORMAT_TWO_STRINGS, LABEL_FINAL_VALUE, counter.value());
        System.out.printf(FORMAT_TWO_STRINGS, LABEL_EXPECTED_VALUE, THREAD_COUNT * INCREMENTS_PER_THREAD);
    }

    /** 受 MyLock 保护的计数器：value 是普通 int，没有任何原子类。 */
    private static final class Counter {

        private final MyLock lock = new MyLock();
        private int value;

        void increment() {
            lock.lock();
            try {
                value++;
            } finally {
                lock.unlock();
            }
        }

        int value() {
            lock.lock();
            try {
                return value;
            } finally {
                lock.unlock();
            }
        }

        int queueLength() {
            return lock.getQueueLength();
        }

        boolean hasQueuedThreads() {
            return lock.hasQueuedThreads();
        }
    }

    /** 极简独占锁：仅实现 AQS 的两个模板钩子，排队/阻塞/唤醒由 AQS 完成。 */
    private static final class MyLock extends AbstractQueuedSynchronizer {

        private static final int UNLOCKED = 0;
        private static final int LOCKED = 1;
        private static final int ACQUIRE_ARG = 1;

        /** 尝试以 CAS 将 state 从 0 改为 1，成功即获得锁。 */
        @Override
        protected boolean tryAcquire(int arg) {
            return compareAndSetState(UNLOCKED, LOCKED);
        }

        /** 释放锁：把 state 复位为 0，返回 true 表示可以继续唤醒后继节点。 */
        @Override
        protected boolean tryRelease(int arg) {
            setState(UNLOCKED);
            return true;
        }

        void lock() {
            // AQS.acquire 内部：tryAcquire 失败 -> 入队 -> park 阻塞
            acquire(ACQUIRE_ARG);
        }

        void unlock() {
            // AQS.release 内部：tryRelease 成功 -> unpark 后继节点
            release(ACQUIRE_ARG);
        }
    }
}
