package jasper.thread.cooperation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第五阶段 · 线程协作与并发工具】Semaphore 信号量限流。
 *
 * <p>信号量维护一组许可（permits）：{@code acquire()} 消费一个许可，许可为 0 时线程进入 AQS 共享队列排队；
 * {@code release()} 归还一个许可并唤醒等待者。它本质是「限流阀门」，典型场景是连接池、停车位等有限资源的并发控制。
 *
 * <p><b>公平性</b>：构造函数 {@code new Semaphore(permits, true)} 开启公平模式，按等待先后 FIFO 发放许可；
 * 默认非公平模式允许线程「插队」，吞吐更高但可能造成线程饥饿。公平性由 AQS 队列的 {@code hasQueuedPredecessors()} 判断实现。
 *
 * <p>本例用 3 个许可限制 8 个线程的并发数，通过原子计数器记录<b>峰值并发</b>，验证并发数始终不超过许可数。
 * {@code tryAcquire(timeout)} 防止永久阻塞，{@code release()} 放在 {@code finally} 保证许可一定归还。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class SemaphoreDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "Semaphore 信号量限流与公平性";

    private static final int PERMITS = 3;
    private static final int THREAD_COUNT = 8;
    private static final long ACQUIRE_TIMEOUT_SECONDS = 2L;
    private static final long HOLD_MILLIS = 60L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private static final String THREAD_NAME_PREFIX = "worker-";
    private static final String LABEL_SEMAPHORE = "信号量配置";
    private static final String LABEL_PEAK = "峰值并发";

    private static final String FORMAT_CONFIG = "%s：公平=%b，可用许可=%d%n";
    private static final String FORMAT_ACQUIRED = "%s：获得许可，当前并发=%d%n";
    private static final String FORMAT_RELEASED = "%s：归还许可%n";
    private static final String FORMAT_TIMEOUT = "%s：获取许可超时，放弃本次任务%n";
    private static final String FORMAT_PEAK = "%s：%d（许可数=%d）%n";

    private static final AtomicInteger ACTIVE_COUNT = new AtomicInteger();
    private static final AtomicInteger MAX_COUNT = new AtomicInteger();

    private SemaphoreDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        // 第二参数为 true 表示公平模式；默认 false 为非公平模式
        Semaphore semaphore = new Semaphore(PERMITS, true);
        System.out.printf(FORMAT_CONFIG, LABEL_SEMAPHORE, semaphore.isFair(), semaphore.availablePermits());

        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            Thread worker = new Thread(() -> work(semaphore), THREAD_NAME_PREFIX + i);
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join(JOIN_TIMEOUT_MILLIS);
        }

        System.out.printf(FORMAT_PEAK, LABEL_PEAK, MAX_COUNT.get(), PERMITS);
    }

    /** 获取许可 -> 访问受限资源 -> 在 finally 中归还许可。 */
    private static void work(Semaphore semaphore) {
        String name = Thread.currentThread().getName();
        boolean acquired = false;
        try {
            acquired = semaphore.tryAcquire(ACQUIRE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!acquired) {
                System.out.printf(FORMAT_TIMEOUT, name);
                return;
            }
            int current = ACTIVE_COUNT.incrementAndGet();
            MAX_COUNT.accumulateAndGet(current, Math::max);
            System.out.printf(FORMAT_ACQUIRED, name, current);
            Thread.sleep(HOLD_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (acquired) {
                // 归还必须在 finally，否则许可泄漏会让后续线程永久等待
                ACTIVE_COUNT.decrementAndGet();
                semaphore.release();
                System.out.printf(FORMAT_RELEASED, name);
            }
        }
    }
}
