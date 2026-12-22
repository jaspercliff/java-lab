package jasper.thread.pool;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第六阶段 · 线程池】四种拒绝策略与自定义拒绝策略。
 *
 * <p>当工作线程数达到 maximumPoolSize 且工作队列已满时，线程池无法接收新任务，
 * 由 {@link RejectedExecutionHandler} 决定如何处理：抛异常、调用者自运行、静默丢弃、丢弃最旧任务或自定义兜底。
 * <p>本例统一构造 core=1、max=1、队列容量=1 的线程池，先用一个常驻任务占满线程、再让一个任务占满队列，
 * 第三个任务必然触发拒绝，从而稳定对比五种策略的表现。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class RejectPolicyDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "四种拒绝策略 + 自定义策略";
    private static final String SETUP_DESC = "统一配置：core=1, max=1, queue=1；BLOCKER 占住线程，TASK-2 占住队列，TASK-3 触发拒绝";
    private static final String POLICY_ABORT = "AbortPolicy（默认：直接抛 RejectedExecutionException）";
    private static final String POLICY_CALLER_RUNS = "CallerRunsPolicy（回退到提交者线程执行）";
    private static final String POLICY_DISCARD = "DiscardPolicy（静默丢弃）";
    private static final String POLICY_DISCARD_OLDEST = "DiscardOldestPolicy（丢弃队首后重试）";
    private static final String POLICY_CUSTOM = "自定义策略（告警 + 限时重试入队）";
    private static final String BLOCKER_TASK = "BLOCKER";
    private static final String QUEUED_TASK = "TASK-2";
    private static final String REJECTED_TASK = "TASK-3";
    private static final String THREAD_NAME_PREFIX = "reject-demo-";
    private static final String FORMAT_POLICY = "【%s】%n";
    private static final String FORMAT_CAUGHT = "  捕获异常：%s%n";
    private static final String FORMAT_RUN = "  任务 %s 由线程 %s 执行%n";
    private static final String FORMAT_EXECUTED = "  最终执行的任务：%s%n";
    private static final String FORMAT_INDENT = "  %s%n";
    private static final String CUSTOM_REJECT_LOG = "自定义策略：记录一条拒绝告警，并尝试限时重新入队";
    private static final String CUSTOM_RETRY_FAILED = "自定义策略：重试入队失败，任务丢弃（生产应落库或发 MQ 兜底）";
    private static final int CORE_POOL_SIZE = 1;
    private static final int MAXIMUM_POOL_SIZE = 1;
    private static final int QUEUE_CAPACITY = 1;
    private static final long KEEP_ALIVE_SECONDS = 30L;
    private static final long RETRY_MILLIS = 100L;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private RejectPolicyDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
        System.out.printf(FORMAT_INDENT, SETUP_DESC);

        demoPolicy(POLICY_ABORT, new ThreadPoolExecutor.AbortPolicy());
        demoPolicy(POLICY_CALLER_RUNS, new ThreadPoolExecutor.CallerRunsPolicy());
        demoPolicy(POLICY_DISCARD, new ThreadPoolExecutor.DiscardPolicy());
        demoPolicy(POLICY_DISCARD_OLDEST, new ThreadPoolExecutor.DiscardOldestPolicy());
        demoPolicy(POLICY_CUSTOM, createCustomHandler());
    }

    /** 用同一种饱和场景驱动不同拒绝策略，并打印最终真正执行过的任务清单。 */
    private static void demoPolicy(String policyName, RejectedExecutionHandler handler) throws InterruptedException {
        System.out.printf(FORMAT_POLICY, policyName);
        List<String> executed = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch blockerLatch = new CountDownLatch(1);
        ThreadPoolExecutor pool = newPool(handler);

        // 第一个任务占满唯一的线程，第二个任务占满唯一的队列位置
        pool.execute(() -> {
            executed.add(BLOCKER_TASK);
            awaitLatch(blockerLatch);
        });
        pool.execute(() -> runTask(QUEUED_TASK, executed));

        // 第三个任务必然触发拒绝策略
        try {
            pool.execute(() -> runTask(REJECTED_TASK, executed));
        } catch (RejectedExecutionException e) {
            System.out.printf(FORMAT_CAUGHT, e.getClass().getSimpleName());
        }

        blockerLatch.countDown();
        shutdownGracefully(pool);
        System.out.printf(FORMAT_EXECUTED, executed);
    }

    /** 记录告警并在有限时间内尝试重新入队，避免关键任务被无声丢弃。 */
    private static RejectedExecutionHandler createCustomHandler() {
        return (runnable, executor) -> {
            System.out.printf(FORMAT_INDENT, CUSTOM_REJECT_LOG);
            try {
                if (!executor.getQueue().offer(runnable, RETRY_MILLIS, TimeUnit.MILLISECONDS)) {
                    System.out.printf(FORMAT_INDENT, CUSTOM_RETRY_FAILED);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
    }

    private static ThreadPoolExecutor newPool(RejectedExecutionHandler handler) {
        return new ThreadPoolExecutor(
                CORE_POOL_SIZE,
                MAXIMUM_POOL_SIZE,
                KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(QUEUE_CAPACITY),
                createThreadFactory(),
                handler);
    }

    private static void runTask(String taskName, List<String> executed) {
        executed.add(taskName);
        System.out.printf(FORMAT_RUN, taskName, Thread.currentThread().getName());
    }

    private static void awaitLatch(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static ThreadFactory createThreadFactory() {
        AtomicInteger index = new AtomicInteger();
        return runnable -> new Thread(runnable, THREAD_NAME_PREFIX + index.incrementAndGet());
    }

    private static void shutdownGracefully(ExecutorService service) throws InterruptedException {
        service.shutdown();
        if (!service.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            service.shutdownNow();
        }
    }
}
