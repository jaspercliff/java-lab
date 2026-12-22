package jasper.thread.pool;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第六阶段 · 线程池】监控指标、自定义 ThreadFactory 与优雅关闭。
 *
 * <p>ThreadPoolExecutor 暴露 getPoolSize / getActiveCount / getQueue / getCompletedTaskCount / getTaskCount
 * 等指标，可接入告警系统做运行时观测；自定义 ThreadFactory 统一线程命名，便于日志定位。
 * <p>关闭方式：shutdown() 停止接收新任务、等已在任务跑完；shutdownNow() 尝试中断正在执行的任务并返回未执行列表；
 * 两者都应配合 awaitTermination 确认线程池真正终止，避免残留线程阻止 JVM 退出。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ThreadPoolMonitorDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "线程池监控与优雅关闭";
    private static final String SECTION_MONITOR = "① 运行期监控：poolSize / activeCount / queued / completed / taskCount";
    private static final String SECTION_SHUTDOWN = "② shutdown()：不再接收新任务，已提交任务跑完后关闭";
    private static final String SECTION_SHUTDOWN_NOW = "③ shutdownNow()：中断进行中的任务，返回尚未执行的任务列表";
    private static final String THREAD_NAME_PREFIX = "monitor-demo-";
    private static final String FORMAT_FACTORY = "  ThreadFactory 创建线程：%s%n";
    private static final String FORMAT_METRICS =
            "  poolSize=%d, activeCount=%d, queued=%d, completed=%d, taskCount=%d%n";
    private static final String FORMAT_REJECTED_NEW = "  shutdown 后提交新任务被拒绝：%s%n";
    private static final String FORMAT_TERMINATED = "  awaitTermination=%b%n";
    private static final String FORMAT_PENDING = "  shutdownNow 返回待执行任务数=%d%n";
    private static final String FORMAT_INTERRUPTED = "  任务[%d] 响应中断，提前退出%n";
    private static final int CORE_POOL_SIZE = 2;
    private static final int MAXIMUM_POOL_SIZE = 4;
    private static final int QUEUE_CAPACITY = 4;
    private static final long KEEP_ALIVE_SECONDS = 30L;
    private static final int TASK_COUNT = 6;
    private static final int SINGLE_THREAD = 1;
    private static final long TASK_SLEEP_MILLIS = 100L;
    private static final long MONITOR_INTERVAL_MILLIS = 50L;
    private static final int MONITOR_TIMES = 3;
    private static final long OBSERVE_MILLIS = 50L;
    private static final int LOOP_COUNT = 20;
    private static final long LOOP_SLEEP_MILLIS = 100L;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private ThreadPoolMonitorDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateMonitor();
        demonstrateShutdown();
        demonstrateShutdownNow();
    }

    /** 分批采样线程池指标，观察任务从"活跃"到"完成"的变化过程。 */
    private static void demonstrateMonitor() throws InterruptedException {
        System.out.println(SECTION_MONITOR);
        AtomicInteger created = new AtomicInteger();
        ThreadPoolExecutor pool = newPool(
                CORE_POOL_SIZE, MAXIMUM_POOL_SIZE, QUEUE_CAPACITY, createNamedFactory(created));
        for (int i = 0; i < TASK_COUNT; i++) {
            pool.execute(() -> sleepQuietly(TASK_SLEEP_MILLIS));
        }
        for (int i = 0; i < MONITOR_TIMES; i++) {
            TimeUnit.MILLISECONDS.sleep(MONITOR_INTERVAL_MILLIS);
            System.out.printf(FORMAT_METRICS,
                    pool.getPoolSize(),
                    pool.getActiveCount(),
                    pool.getQueue().size(),
                    pool.getCompletedTaskCount(),
                    pool.getTaskCount());
        }
        shutdownGracefully(pool);
    }

    /** shutdown 后新任务被拒绝，但已提交任务继续执行；awaitTermination 确认最终终止。 */
    private static void demonstrateShutdown() throws InterruptedException {
        System.out.println(SECTION_SHUTDOWN);
        AtomicInteger created = new AtomicInteger();
        ThreadPoolExecutor pool = newPool(
                SINGLE_THREAD, SINGLE_THREAD, QUEUE_CAPACITY, createNamedFactory(created));
        pool.execute(() -> sleepQuietly(TASK_SLEEP_MILLIS));
        pool.shutdown();
        try {
            pool.execute(() -> {
                //  shutdown 后不应再接收新任务
            });
        } catch (RejectedExecutionException e) {
            System.out.printf(FORMAT_REJECTED_NEW, e.getClass().getSimpleName());
        }
        System.out.printf(FORMAT_TERMINATED, pool.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS));
    }

    /** shutdownNow 中断正在运行的任务；任务必须检查中断标志才能及时退出。 */
    private static void demonstrateShutdownNow() throws InterruptedException {
        System.out.println(SECTION_SHUTDOWN_NOW);
        AtomicInteger created = new AtomicInteger();
        ThreadPoolExecutor pool = newPool(
                SINGLE_THREAD, SINGLE_THREAD, QUEUE_CAPACITY, createNamedFactory(created));
        for (int i = 0; i < TASK_COUNT; i++) {
            final int taskId = i;
            pool.execute(() -> runInterruptibleTask(taskId));
        }
        TimeUnit.MILLISECONDS.sleep(OBSERVE_MILLIS);
        List<Runnable> pending = pool.shutdownNow();
        System.out.printf(FORMAT_PENDING, pending.size());
        pool.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    /** 可被中断的模拟任务：每轮检查中断标志，收到中断后立即退出。 */
    private static void runInterruptibleTask(int taskId) {
        for (int i = 0; i < LOOP_COUNT; i++) {
            if (Thread.currentThread().isInterrupted()) {
                System.out.printf(FORMAT_INTERRUPTED, taskId);
                return;
            }
            try {
                TimeUnit.MILLISECONDS.sleep(LOOP_SLEEP_MILLIS);
            } catch (InterruptedException e) {
                System.out.printf(FORMAT_INTERRUPTED, taskId);
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static ThreadPoolExecutor newPool(
            int corePoolSize, int maximumPoolSize, int queueCapacity, ThreadFactory factory) {
        return new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                factory,
                new ThreadPoolExecutor.AbortPolicy());
    }

    /** 自定义 ThreadFactory 统一命名并统计创建数量，便于生产排查。 */
    private static ThreadFactory createNamedFactory(AtomicInteger created) {
        return runnable -> {
            Thread thread = new Thread(runnable, THREAD_NAME_PREFIX + created.incrementAndGet());
            System.out.printf(FORMAT_FACTORY, thread.getName());
            return thread;
        };
    }

    private static void sleepQuietly(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void shutdownGracefully(ExecutorService service) throws InterruptedException {
        service.shutdown();
        if (!service.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            service.shutdownNow();
        }
    }
}
