package jasper.thread.cooperation;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

/**
 * 【第五阶段 · 线程协作与并发工具】LockSupport 的 park / unpark 与许可语义。
 *
 * <p>{@link LockSupport} 是 AQS 与 JUC 锁的底层阻塞原语：每个线程关联一个<b>许可（permit）</b>， {@code park()} 消费许可并阻塞，{@code unpark(thread)}
 * 发放许可并唤醒指定线程。
 *
 * <p>核心语义：
 *
 * <ul>
 *   <li><b>无需锁</b>：不像 wait/notify 必须在 synchronized 内，park/unpark 可在任意位置调用。
 *   <li><b>许可最多一个</b>：连续 unpark 多次不会累积，park 最多被满足一次，之后仍会阻塞。
 *   <li><b>先 unpark 后 park 不死锁</b>：许可会「记账」，线程稍后调用 park 时直接消费它立即返回——这是与 wait/notify 最大的区别（notify 早于 wait 会丢失信号）。
 *   <li><b>中断不抛异常</b>：线程被中断时 park 立即返回，但<b>不改变中断标记</b>；wait 被中断则抛 {@link InterruptedException} 并清除标记。
 *   <li>带 blocker 参数的 park 便于线程 dump 诊断（{@code getBlocker(thread)}）。
 * </ul>
 *
 * <p>本例依次演示基本 park/unpark、先 unpark 后 park、许可不累积、中断唤醒四种行为， 所有 park 都用带超时版本或由 main 显式 unpark，保证程序能正常结束。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class LockSupportDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "LockSupport park / unpark 许可语义";

    private static final long OBSERVE_MILLIS = 50L;
    private static final long EARLY_UNPARK_SLEEP_MILLIS = 30L;
    private static final long PARK_NANOS = 200_000_000L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;
    private static final long EARLY_JOIN_TIMEOUT_MILLIS = 1_000L;

    private static final String WORKER_THREAD_NAME = "lock-support-worker";
    private static final String EARLY_THREAD_NAME = "early-unpark-worker";
    private static final String PERMIT_THREAD_NAME = "permit-worker";
    private static final String INTERRUPT_THREAD_NAME = "interrupt-worker";

    private static final String MESSAGE_BEFORE_PARK = "worker：准备 park，等待许可";
    private static final String MESSAGE_AFTER_PARK = "worker：已获得许可，park 返回";
    private static final String LABEL_BLOCKER = "park 时的 blocker";
    private static final String LABEL_EARLY_UNPARK = "先 unpark 后 park 是否未阻塞";
    private static final String LABEL_FIRST_PARK = "第一次 parkNanos 耗时（消费许可，立即返回）";
    private static final String LABEL_SECOND_PARK = "第二次 parkNanos 耗时（无许可，等待超时）";
    private static final String LABEL_INTERRUPT = "中断时 park 返回且不清除中断标记";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_BOOLEAN = "%s：%b%n";
    private static final String FORMAT_MILLIS = "%s：%d ms%n";

    private static final AtomicLong FIRST_PARK_MILLIS = new AtomicLong();
    private static final AtomicLong SECOND_PARK_MILLIS = new AtomicLong();
    private static final AtomicBoolean INTERRUPT_FLAG = new AtomicBoolean();

    private LockSupportDemo() {}

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        basicParkAndUnpark();
        unparkBeforePark();
        permitDoesNotAccumulate();
        interruptWakesPark();
    }

    /** 场景一：park 阻塞，unpark 唤醒；blocker 可用于线程诊断。 */
    private static void basicParkAndUnpark() throws InterruptedException {
        Object blocker = new Object();
        Thread worker =
                new Thread(
                        () -> {
                            System.out.println(MESSAGE_BEFORE_PARK);
                            LockSupport.park(blocker);
                            System.out.println(MESSAGE_AFTER_PARK);
                        },
                        WORKER_THREAD_NAME);
        worker.start();
        Thread.sleep(OBSERVE_MILLIS);
        System.out.printf(FORMAT_TWO_STRINGS, LABEL_BLOCKER, String.valueOf(LockSupport.getBlocker(worker)));
        LockSupport.unpark(worker);
        worker.join(JOIN_TIMEOUT_MILLIS);
    }

    /** 场景二：许可可提前发放——先 unpark 再 park，线程不会错过信号而死锁。 */
    private static void unparkBeforePark() throws InterruptedException {
        Thread worker =
                new Thread(
                        () -> {
                            try {
                                // 睡一小会儿，确保 main 的 unpark 已经发生
                                Thread.sleep(EARLY_UNPARK_SLEEP_MILLIS);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            // 许可已存在，park 立即消费它并返回
                            LockSupport.park();
                        },
                        EARLY_THREAD_NAME);

        // 注意：在 start 之前发放许可，许可会挂在线程对象上
        LockSupport.unpark(worker);
        worker.start();
        worker.join(EARLY_JOIN_TIMEOUT_MILLIS);
        System.out.printf(FORMAT_BOOLEAN, LABEL_EARLY_UNPARK, !worker.isAlive());
    }

    /** 场景三：连续两次 unpark 只产生一个许可，第二次 park 会等到超时。 */
    private static void permitDoesNotAccumulate() throws InterruptedException {
        Thread worker =
                new Thread(
                        () -> {
                            LockSupport.unpark(Thread.currentThread());
                            LockSupport.unpark(Thread.currentThread());

                            long firstStart = System.nanoTime();
                            LockSupport.parkNanos(PARK_NANOS);
                            FIRST_PARK_MILLIS.set(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - firstStart));

                            long secondStart = System.nanoTime();
                            LockSupport.parkNanos(PARK_NANOS);
                            SECOND_PARK_MILLIS.set(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - secondStart));
                        },
                        PERMIT_THREAD_NAME);
        worker.start();
        worker.join(JOIN_TIMEOUT_MILLIS);
        System.out.printf(FORMAT_MILLIS, LABEL_FIRST_PARK, FIRST_PARK_MILLIS.get());
        System.out.printf(FORMAT_MILLIS, LABEL_SECOND_PARK, SECOND_PARK_MILLIS.get());
    }

    /** 场景四：中断状态下 park 立即返回，不抛异常且不清除中断标记。 */
    private static void interruptWakesPark() throws InterruptedException {
        Thread worker =
                new Thread(
                        () -> {
                            Thread.currentThread().interrupt();
                            LockSupport.park();
                            INTERRUPT_FLAG.set(Thread.currentThread().isInterrupted());
                        },
                        INTERRUPT_THREAD_NAME);
        worker.start();
        worker.join(JOIN_TIMEOUT_MILLIS);
        System.out.printf(FORMAT_BOOLEAN, LABEL_INTERRUPT, INTERRUPT_FLAG.get());
    }
}
