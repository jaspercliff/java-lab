package jasper.thread.pool;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第六阶段 · 线程池】execute() 与 submit() 的区别。
 *
 * <p>execute(Runnable) 直接把任务交给工作线程执行，任务抛出的异常会穿透到线程顶层，
 * 触发 {@link Thread.UncaughtExceptionHandler}，并导致该 Worker 退出。
 * <p>submit(Callable/Runnable) 会先把任务包装成 FutureTask：异常被捕获并存入 outcome，工作线程不会打印未捕获异常，
 * 只有当调用 Future#get() 时才以 {@link ExecutionException} 抛出；同时 get() 还能取回返回值。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ExecuteVsSubmitDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "execute 与 submit 的异常处理 / 返回值差异";
    private static final String SECTION_EXECUTE = "① execute(Runnable)：异常直接抛到工作线程，触发 UncaughtExceptionHandler";
    private static final String SECTION_SUBMIT_EXCEPTION = "② submit(Callable)：异常被封装进 Future，get() 时才抛 ExecutionException";
    private static final String SECTION_RETURN = "③ submit 的返回值：Callable 有值，Runnable 成功完成时 get() 为 null";
    private static final String THREAD_NAME_PREFIX = "execute-vs-submit-";
    private static final String ERROR_MESSAGE = "任务故意抛出的异常";
    private static final String UNCAUGHT_LABEL = "UncaughtExceptionHandler 捕获";
    private static final String FORMAT_UNCAUGHT = "  %s：线程=%s，异常=%s%n";
    private static final String FORMAT_EXECUTION_EXCEPTION = "  get() 抛出 ExecutionException，cause=%s%n";
    private static final String FORMAT_RESULT = "  submit(Callable) 返回=%d%n";
    private static final String FORMAT_RUNNABLE_FUTURE = "  submit(Runnable) 的 get()=%s%n";
    private static final int POOL_SIZE = 2;
    private static final int RESULT_VALUE = 42;
    private static final long OBSERVE_MILLIS = 100L;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private ExecuteVsSubmitDemo() {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateExecute();
        demonstrateSubmitException();
        demonstrateReturnValues();
    }

    /** execute 路径：异常无人"接住"，全局未捕获异常处理器会打印，线程池会补充新 Worker。 */
    private static void demonstrateExecute() throws InterruptedException {
        System.out.println(SECTION_EXECUTE);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        pool.execute(() -> {
            throw new IllegalStateException(ERROR_MESSAGE);
        });
        Thread.sleep(OBSERVE_MILLIS);
        shutdownGracefully(pool);
    }

    /** submit 路径：异常被 FutureTask 吞入 outcome，本段不会触发 UncaughtExceptionHandler。 */
    private static void demonstrateSubmitException() throws InterruptedException {
        System.out.println(SECTION_SUBMIT_EXCEPTION);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        Callable<Integer> failingTask = () -> {
            throw new IllegalStateException(ERROR_MESSAGE);
        };
        Future<Integer> future = pool.submit(failingTask);
        try {
            future.get();
        } catch (ExecutionException e) {
            System.out.printf(FORMAT_EXECUTION_EXCEPTION, e.getCause().getMessage());
        }
        shutdownGracefully(pool);
    }

    /** Callable 的返回值可通过 get() 取回；Runnable 的任务体没有返回值，成功完成时 get() 为 null。 */
    private static void demonstrateReturnValues() throws InterruptedException, ExecutionException {
        System.out.println(SECTION_RETURN);
        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        Future<Integer> callableFuture = pool.submit(() -> RESULT_VALUE);
        System.out.printf(FORMAT_RESULT, callableFuture.get());

        Future<?> runnableFuture = pool.submit(() -> {
            // 无返回值的任务体：成功完成时 get() 返回 null
        });
        System.out.printf(FORMAT_RUNNABLE_FUTURE, String.valueOf(runnableFuture.get()));
        shutdownGracefully(pool);
    }

    /** 线程工厂显式设置未捕获异常处理器，让 execute 路径的异常可见。 */
    private static ThreadFactory createThreadFactory() {
        AtomicInteger index = new AtomicInteger();
        return runnable -> {
            Thread thread = new Thread(runnable, THREAD_NAME_PREFIX + index.incrementAndGet());
            thread.setUncaughtExceptionHandler((t, e) ->
                    System.out.printf(FORMAT_UNCAUGHT, UNCAUGHT_LABEL, t.getName(), e.getMessage()));
            return thread;
        };
    }

    private static void shutdownGracefully(ExecutorService service) throws InterruptedException {
        service.shutdown();
        if (!service.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            service.shutdownNow();
        }
    }
}
