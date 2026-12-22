package jasper.thread.cooperation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 【第五阶段 · 线程协作与并发工具】CountDownLatch 一次性计数器。
 *
 * <p>内部基于 AQS 共享模式：构造时给定计数 {@code N}，{@code countDown()} 通过 CAS 把 state 减 1；
 * state 归零后唤醒所有在 {@code await()} 上排队的线程。计数<b>只能减不能加</b>，归零后再调用
 * {@code await()} 会立即返回，因此是<b>一次性</b>的门栓，需要复用请用 {@code CyclicBarrier}。
 *
 * <p>本例演示两个经典用法：
 * <ul>
 *     <li><b>发令枪</b>：计数为 1 的 startGate 让所有任务在同一时刻起跑。</li>
 *     <li><b>汇总等待</b>：计数为任务数的 doneLatch 让主线程等待全部任务完成后再收尾。</li>
 * </ul>
 * <p>{@code countDown()} 放在 {@code finally} 中保证任务异常时也能递减；{@code await()} 带超时防止永久阻塞。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class CountDownLatchDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "CountDownLatch 主线程等待多任务完成";

    private static final int GATE_COUNT = 1;
    private static final int TASK_COUNT = 6;
    private static final int FIRST_TASK_ID = 1;
    private static final long PREPARE_MILLIS = 50L;
    private static final long WORK_MILLIS = 40L;
    private static final long AWAIT_TIMEOUT_SECONDS = 5L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private static final String TASK_THREAD_NAME_PREFIX = "task-";
    private static final String MESSAGE_GATE_OPEN = "发令枪响，所有任务同时开始";
    private static final String LABEL_ALL_DONE = "全部任务完成";
    private static final String LABEL_ELAPSED = "总耗时";

    private static final String FORMAT_TASK_DONE = "%s：任务 %d 完成%n";
    private static final String FORMAT_RESULT = "%s：%b%n";
    private static final String FORMAT_ELAPSED = "%s：%d ms%n";

    private CountDownLatchDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        CountDownLatch startGate = new CountDownLatch(GATE_COUNT);
        CountDownLatch doneLatch = new CountDownLatch(TASK_COUNT);
        List<Thread> workers = new ArrayList<>();

        for (int id = FIRST_TASK_ID; id <= TASK_COUNT; id++) {
            final int taskId = id;
            Thread worker = new Thread(() -> runTask(taskId, startGate, doneLatch), TASK_THREAD_NAME_PREFIX + taskId);
            workers.add(worker);
            worker.start();
        }

        // 留一点时间让所有任务都到达起跑线，再打开发令枪
        Thread.sleep(PREPARE_MILLIS);
        long startNanos = System.nanoTime();
        System.out.println(MESSAGE_GATE_OPEN);
        startGate.countDown();

        boolean allDone = doneLatch.await(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
        for (Thread worker : workers) {
            worker.join(JOIN_TIMEOUT_MILLIS);
        }

        System.out.printf(FORMAT_RESULT, LABEL_ALL_DONE, allDone);
        System.out.printf(FORMAT_ELAPSED, LABEL_ELAPSED, elapsedMillis);
    }

    /** 单个任务：先等发令枪，再执行业务，无论成败都在 finally 中递减完成计数。 */
    private static void runTask(int taskId, CountDownLatch startGate, CountDownLatch doneLatch) {
        try {
            startGate.await(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            Thread.sleep(WORK_MILLIS);
            System.out.printf(FORMAT_TASK_DONE, Thread.currentThread().getName(), taskId);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // 必须放在 finally，否则某任务异常会让主线程永远等不到归零
            doneLatch.countDown();
        }
    }
}
