package jasper.thread.cooperation;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第五阶段 · 线程协作与并发工具】CyclicBarrier 可复用屏障。
 *
 * <p>让一组线程互相等待，直到<b>所有线程都到达屏障点</b>才一起放行；最后一个到达的线程会先执行构造时传入的
 * <b>屏障动作（barrierAction）</b>，再打开屏障。放行后计数自动重置，可以重复用于下一阶段，因此叫「循环」屏障。
 *
 * <p>内部同样基于 AQS：每线程 {@code await()} 时计数减 1，归零时由最后一个线程执行屏障动作并唤醒全部等待者。
 * 若某个线程被中断或超时，屏障进入<b>破损（broken）</b>状态，其他等待线程会收到 {@link BrokenBarrierException}。
 *
 * <p>本例让 3 个 worker 连续跑 2 个阶段，每阶段都在屏障处集合，观察屏障动作被执行 2 次——直观体现「可复用」。
 * 所有 {@code await()} 均带超时，避免某个线程缺席时永久卡死。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class CyclicBarrierDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "CyclicBarrier 可复用屏障与屏障动作";

    private static final int BARRIER_PARTIES = 3;
    private static final int PHASE_COUNT = 2;
    private static final int FIRST_PHASE = 1;
    private static final long WORK_MILLIS = 30L;
    private static final long AWAIT_TIMEOUT_SECONDS = 5L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private static final String WORKER_THREAD_NAME_PREFIX = "worker-";
    private static final String LABEL_BARRIER_ACTION = "屏障动作";

    private static final String FORMAT_PHASE_START = "%s：第 %d 阶段开始%n";
    private static final String FORMAT_PHASE_DONE = "%s：第 %d 阶段完成，到达屏障%n";
    private static final String FORMAT_BARRIER_ACTION = "%s：%d 个线程全部到达，汇总第 %d 阶段结果%n";
    private static final String FORMAT_BARRIER_ERROR = "%s：屏障等待失败（%s），退出%n";

    private CyclicBarrierDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        AtomicInteger generation = new AtomicInteger();
        CyclicBarrier barrier = new CyclicBarrier(BARRIER_PARTIES, () ->
                System.out.printf(FORMAT_BARRIER_ACTION, LABEL_BARRIER_ACTION, BARRIER_PARTIES, generation.incrementAndGet()));

        Thread[] workers = new Thread[BARRIER_PARTIES];
        for (int i = 0; i < BARRIER_PARTIES; i++) {
            workers[i] = new Thread(() -> runPhases(barrier), WORKER_THREAD_NAME_PREFIX + i);
            workers[i].start();
        }
        for (Thread worker : workers) {
            worker.join(JOIN_TIMEOUT_MILLIS);
        }
    }

    /** 每个 worker 跑完两个阶段，每阶段结束都在同一屏障处等齐。 */
    private static void runPhases(CyclicBarrier barrier) {
        String name = Thread.currentThread().getName();
        try {
            for (int phase = FIRST_PHASE; phase <= PHASE_COUNT; phase++) {
                System.out.printf(FORMAT_PHASE_START, name, phase);
                // 用 phase 作为耗时倍数，让各阶段耗时不同，错开到达屏障的时间
                Thread.sleep(WORK_MILLIS * phase);
                System.out.printf(FORMAT_PHASE_DONE, name, phase);
                barrier.await(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf(FORMAT_BARRIER_ERROR, name, e.getClass().getSimpleName());
        } catch (Exception e) {
            // BrokenBarrierException / TimeoutException 都会走到这里
            System.out.printf(FORMAT_BARRIER_ERROR, name, e.getClass().getSimpleName());
        }
    }
}
