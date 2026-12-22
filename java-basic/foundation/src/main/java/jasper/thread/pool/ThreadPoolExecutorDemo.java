package jasper.thread.pool;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第六阶段 · 线程池】ThreadPoolExecutor 七大参数、执行流程与 Worker。
 *
 * <p>七大构造参数：corePoolSize、maximumPoolSize、keepAliveTime、unit、workQueue、threadFactory、handler。
 * <p>执行流程遵循"先核心、再队列、后最大、最后拒绝"：任务先占用核心线程，核心满则入队，
 * 队列也满才创建到 maximumPoolSize 的非核心线程，仍饱和才触发拒绝策略。
 * <p>工作线程被封装为 Worker（继承 AQS），runWorker 循环从 BlockingQueue 取任务执行；
 * 队列是否有界直接决定 maximumPoolSize 与 keepAliveTime 是否"看得见"效果。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ThreadPoolExecutorDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "ThreadPoolExecutor 七大参数与执行流程";
    private static final String SECTION_FLOW = "① 执行流程：core → queue → max → reject（用门闩让任务停留，便于观察线程数增长）";
    private static final String SECTION_QUEUE = "② BlockingQueue 的角色：有界 / 无界对 maximumPoolSize 生效的影响";
    private static final String SECTION_WORKER = "③ Worker 与 runWorker：源码视角的运行机制";
    private static final String STAGE_CORE = "core 阶段（提交 2 个）";
    private static final String STAGE_QUEUE = "queue 阶段（提交 4 个）";
    private static final String STAGE_MAX = "max 阶段（提交 6 个）";
    private static final String THREAD_NAME_PREFIX = "tpe-demo-";
    private static final String WORKER_DESC_1 =
            "  Worker 是 ThreadPoolExecutor 的内部类，继承 AQS 并实现 Runnable，构造时绑定 firstTask 与底层线程。";
    private static final String WORKER_DESC_2 =
            "  runWorker 循环：先执行 firstTask，之后 while (task != null || (task = getTask()) != null) 持续取任务。";
    private static final String WORKER_DESC_3 =
            "  getTask 在队列上空则阻塞；非核心线程 poll 超过 keepAliveTime 返回 null，Worker 退出、线程数收缩。";
    private static final String WORKER_DESC_4 =
            "  执行前后通过 AQS 独占锁避免并发中断；finally 中执行 processWorkerExit 清理并按需补充 Worker。";
    private static final String FORMAT_STAGE_STATE = "  %s：poolSize=%d, active=%d, queued=%d%n";
    private static final String FORMAT_WORKER_THREAD = "  任务[%d] 由工作线程 %s 执行%n";
    private static final String FORMAT_UNBOUNDED = "  无界 LinkedBlockingQueue：poolSize=%d（maximumPoolSize 形同虚设）%n";
    private static final String FORMAT_BOUNDED = "  有界 ArrayBlockingQueue：poolSize=%d（maximumPoolSize 生效）%n";
    private static final int CORE_POOL_SIZE = 2;
    private static final int MAXIMUM_POOL_SIZE = 4;
    private static final int QUEUE_CAPACITY = 2;
    private static final long KEEP_ALIVE_SECONDS = 30L;
    private static final int TASK_COUNT = 6;
    private static final long OBSERVE_MILLIS = 30L;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private ThreadPoolExecutorDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateExecutionFlow();
        demonstrateQueueImpact();
        explainWorker();
    }

    /** 按批次提交任务并观察 poolSize / active / queued，验证 core → queue → max 的扩容顺序。 */
    private static void demonstrateExecutionFlow() throws InterruptedException {
        System.out.println(SECTION_FLOW);
        CountDownLatch gate = new CountDownLatch(1);
        ThreadPoolExecutor pool = newPool(new ArrayBlockingQueue<>(QUEUE_CAPACITY));
        for (int i = 0; i < TASK_COUNT; i++) {
            final int taskId = i;
            pool.execute(() -> {
                awaitGate(gate);
                System.out.printf(FORMAT_WORKER_THREAD, taskId, Thread.currentThread().getName());
            });
            if (i == CORE_POOL_SIZE - 1) {
                printState(STAGE_CORE, pool);
            }
            if (i == CORE_POOL_SIZE + QUEUE_CAPACITY - 1) {
                printState(STAGE_QUEUE, pool);
            }
        }
        printState(STAGE_MAX, pool);
        gate.countDown();
        shutdownGracefully(pool);
    }

    /** 同样提交 6 个任务：无界队列只建核心线程；有界队列才会按需扩到最大线程数。 */
    private static void demonstrateQueueImpact() throws InterruptedException {
        System.out.println(SECTION_QUEUE);

        CountDownLatch unboundedGate = new CountDownLatch(1);
        ThreadPoolExecutor unbounded = newPool(new LinkedBlockingQueue<>());
        submitHeldTasks(unbounded, unboundedGate, TASK_COUNT);
        Thread.sleep(OBSERVE_MILLIS);
        System.out.printf(FORMAT_UNBOUNDED, unbounded.getPoolSize());
        unboundedGate.countDown();
        shutdownGracefully(unbounded);

        CountDownLatch boundedGate = new CountDownLatch(1);
        ThreadPoolExecutor bounded = newPool(new ArrayBlockingQueue<>(QUEUE_CAPACITY));
        submitHeldTasks(bounded, boundedGate, TASK_COUNT);
        Thread.sleep(OBSERVE_MILLIS);
        System.out.printf(FORMAT_BOUNDED, bounded.getPoolSize());
        boundedGate.countDown();
        shutdownGracefully(bounded);
    }

    /** 用统一的七大参数构造线程池，便于对照有界 / 无界队列的差异。 */
    private static ThreadPoolExecutor newPool(BlockingQueue<Runnable> workQueue) {
        return new ThreadPoolExecutor(
                CORE_POOL_SIZE,
                MAXIMUM_POOL_SIZE,
                KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS,
                workQueue,
                createThreadFactory(),
                new ThreadPoolExecutor.AbortPolicy());
    }

    /** 提交被门闩阻塞的任务，使线程池无法快速回收线程，从而放大参数差异。 */
    private static void submitHeldTasks(ThreadPoolExecutor pool, CountDownLatch gate, int count) {
        for (int i = 0; i < count; i++) {
            pool.execute(() -> awaitGate(gate));
        }
    }

    private static void awaitGate(CountDownLatch gate) {
        try {
            gate.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void printState(String stage, ThreadPoolExecutor pool) throws InterruptedException {
        Thread.sleep(OBSERVE_MILLIS);
        System.out.printf(FORMAT_STAGE_STATE,
                stage, pool.getPoolSize(), pool.getActiveCount(), pool.getQueue().size());
    }

    /** 集中说明 Worker 的设计要点（无额外副作用，便于对照源码理解）。 */
    private static void explainWorker() {
        System.out.println(SECTION_WORKER);
        System.out.println(WORKER_DESC_1);
        System.out.println(WORKER_DESC_2);
        System.out.println(WORKER_DESC_3);
        System.out.println(WORKER_DESC_4);
    }

    private static ThreadFactory createThreadFactory() {
        AtomicInteger index = new AtomicInteger();
        return runnable -> new Thread(runnable, THREAD_NAME_PREFIX + index.incrementAndGet());
    }

    private static void shutdownGracefully(ThreadPoolExecutor pool) throws InterruptedException {
        pool.shutdown();
        if (!pool.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
    }
}
