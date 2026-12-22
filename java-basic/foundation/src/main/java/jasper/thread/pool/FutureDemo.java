package jasper.thread.pool;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第六阶段 · 线程池】Future 与 FutureTask：get 阻塞、cancel、isDone。
 *
 * <p>{@link Future} 代表一个异步计算的结果：{@code get()} 在任务未完成时阻塞，完成后立即返回；
 * {@code isDone()} 非阻塞查询结果状态；{@code cancel(true)} 会尝试以中断方式取消正在执行的任务。
 * <p>{@link FutureTask} 是 Future 的标准实现，同时实现 Runnable，既能交给 ExecutorService 执行，
 * 也能直接交给 Thread 执行，是理解 submit 底层封装的关键。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class FutureDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "Future / FutureTask 演示";
    private static final String SECTION_SUBMIT = "① ExecutorService.submit 返回 Future：get 阻塞 / isDone";
    private static final String SECTION_FUTURETASK = "② FutureTask 作为 Runnable 直接交给 Thread 执行";
    private static final String SECTION_CANCEL = "③ cancel(true) 中断运行中任务，随后 get() 抛 CancellationException";
    private static final String SECTION_TIMEOUT = "④ get(timeout) 超时抛 TimeoutException（任务本身继续运行）";
    private static final String LABEL_SUBMIT = "submit Future";
    private static final String LABEL_FUTURETASK = "FutureTask";
    private static final String FUTURETASK_THREAD_NAME = "future-task-worker";
    private static final String CANCELLED_MESSAGE = "  get() 抛出 CancellationException（任务已取消）";
    private static final String FORMAT_IS_DONE = "  %s：isDone=%b%n";
    private static final String FORMAT_RESULT = "  %s：get()=%d，isDone=%b%n";
    private static final String FORMAT_CANCEL = "  cancel(true)=%b，isDone=%b%n";
    private static final String FORMAT_TIMEOUT = "  get(timeout) 抛出 %s%n";
    private static final String THREAD_NAME_PREFIX = "future-demo-";
    private static final int POOL_SIZE = 2;
    private static final int TASK_RESULT = 100;
    private static final long CALLABLE_SLEEP_MILLIS = 200L;
    private static final long TIMEOUT_MILLIS = 50L;
    private static final long OBSERVE_MILLIS = 50L;
    private static final int LOOP_COUNT = 20;
    private static final long LOOP_SLEEP_MILLIS = 50L;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private FutureDemo() {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateSubmitFuture();
        demonstrateFutureTask();
        demonstrateCancel();
        demonstrateTimeout();
    }

    /** submit 返回的 Future 在任务完成前 isDone=false，get() 会阻塞直到结果就绪。 */
    private static void demonstrateSubmitFuture() throws InterruptedException, ExecutionException {
        System.out.println(SECTION_SUBMIT);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        Future<Integer> future = pool.submit(() -> {
            TimeUnit.MILLISECONDS.sleep(CALLABLE_SLEEP_MILLIS);
            return TASK_RESULT;
        });
        System.out.printf(FORMAT_IS_DONE, LABEL_SUBMIT, future.isDone());
        int result = future.get();
        System.out.printf(FORMAT_RESULT, LABEL_SUBMIT, result, future.isDone());
        shutdownGracefully(pool);
    }

    /** FutureTask 自身实现 Runnable，可脱离线程池，由普通 Thread 驱动。 */
    private static void demonstrateFutureTask() throws InterruptedException, ExecutionException {
        System.out.println(SECTION_FUTURETASK);
        FutureTask<Integer> task = new FutureTask<>(() -> {
            TimeUnit.MILLISECONDS.sleep(CALLABLE_SLEEP_MILLIS);
            return TASK_RESULT;
        });
        Thread thread = new Thread(task, FUTURETASK_THREAD_NAME);
        thread.start();
        System.out.printf(FORMAT_IS_DONE, LABEL_FUTURETASK, task.isDone());
        System.out.printf(FORMAT_RESULT, LABEL_FUTURETASK, task.get(), task.isDone());
        thread.join();
    }

    /** cancel(true) 会中断任务线程；任务需响应中断标志才能及时退出。 */
    private static void demonstrateCancel() throws InterruptedException {
        System.out.println(SECTION_CANCEL);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        Runnable cancellableTask = () -> {
            for (int i = 0; i < LOOP_COUNT; i++) {
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                try {
                    TimeUnit.MILLISECONDS.sleep(LOOP_SLEEP_MILLIS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        };
        Future<?> future = pool.submit(cancellableTask);
        TimeUnit.MILLISECONDS.sleep(OBSERVE_MILLIS); // 确保任务已经开始运行
        boolean cancelled = future.cancel(true);
        System.out.printf(FORMAT_CANCEL, cancelled, future.isDone());
        try {
            future.get();
        } catch (CancellationException e) {
            System.out.println(CANCELLED_MESSAGE);
        } catch (ExecutionException e) {
            Thread.currentThread().interrupt();
        }
        shutdownGracefully(pool);
    }

    /** 限时 get 只让调用方提前返回，并不取消后台任务；本例任务随后仍会正常完成。 */
    private static void demonstrateTimeout() throws InterruptedException {
        System.out.println(SECTION_TIMEOUT);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        Future<Integer> future = pool.submit(() -> {
            TimeUnit.MILLISECONDS.sleep(CALLABLE_SLEEP_MILLIS);
            return TASK_RESULT;
        });
        try {
            future.get(TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            System.out.printf(FORMAT_TIMEOUT, e.getClass().getSimpleName());
        } catch (ExecutionException e) {
            Thread.currentThread().interrupt();
        }
        shutdownGracefully(pool);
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
