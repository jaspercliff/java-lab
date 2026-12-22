package jasper.thread.pool;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第六阶段 · 线程池】Executor 体系与 execute / submit。
 *
 * <p>{@link Executor} 是顶层函数式接口，仅定义 {@code void execute(Runnable)}，把"任务提交"与"任务执行"解耦。
 * <p>{@link ExecutorService} 继承 Executor，补充了 {@code submit}（返回 Future）、批量提交与生命周期管理（shutdown 等）。
 * <p>本例先用 Executor 视角提交 Runnable，再用 ExecutorService 的 submit 提交 Callable 并回收返回值，最后统一优雅关闭。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ExecutorServiceDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "Executor / ExecutorService 体系演示";
    private static final String SECTION_EXECUTOR = "① Executor 顶层接口：只有 execute(Runnable)，无返回值、无生命周期方法";
    private static final String SECTION_SUBMIT = "② ExecutorService：submit(Callable) 可获取 Future 返回值";
    private static final String THREAD_NAME_PREFIX = "executor-demo-";
    private static final String RUNNABLE_FUTURE_LABEL = "submit(Runnable) 的 get() 结果";
    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_EXECUTE_TASK = "execute 任务[%d] 由 %s 执行%n";
    private static final String FORMAT_TASK_RESULT = "任务[%d] 由 %s 执行，返回值=%d%n";
    private static final int POOL_SIZE = 3;
    private static final int TASK_COUNT = 5;
    private static final int RESULT_FACTOR = 10;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private ExecutorServiceDemo() {
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateExecutor();
        demonstrateSubmit();
    }

    /** 以 Executor 视角使用线程池：只能提交 Runnable，关闭需借助具体的 ExecutorService。 */
    private static void demonstrateExecutor() throws InterruptedException {
        System.out.println(SECTION_EXECUTOR);
        ExecutorService service = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        Executor executor = service; // 向上转型：Executor 是顶层抽象
        for (int i = 0; i < TASK_COUNT; i++) {
            final int taskId = i;
            executor.execute(() -> System.out.printf(
                    FORMAT_EXECUTE_TASK, taskId, Thread.currentThread().getName()));
        }
        shutdownGracefully(service);
    }

    /** submit 把任务包装为 FutureTask，调用方通过 get() 回收计算结果。 */
    private static void demonstrateSubmit() throws InterruptedException, ExecutionException {
        System.out.println(SECTION_SUBMIT);
        ExecutorService service = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < TASK_COUNT; i++) {
            final int taskId = i;
            futures.add(service.submit(() -> String.format(
                    FORMAT_TASK_RESULT, taskId, Thread.currentThread().getName(), compute(taskId))));
        }
        for (Future<String> future : futures) {
            System.out.print(future.get());
        }

        // submit(Runnable) 也返回 Future，但任务成功完成时 get() 结果为 null
        Future<?> runnableFuture = service.submit(() -> {
            compute(0);
        });
        System.out.printf(FORMAT_TWO_STRINGS, RUNNABLE_FUTURE_LABEL, String.valueOf(runnableFuture.get()));
        shutdownGracefully(service);
    }

    /** 模拟一个带计算量的任务，返回可预测的结果。 */
    private static int compute(int taskId) {
        return taskId * RESULT_FACTOR;
    }

    /** 自定义 ThreadFactory：统一线程命名，便于日志排查。 */
    private static ThreadFactory createThreadFactory() {
        AtomicInteger index = new AtomicInteger();
        return runnable -> new Thread(runnable, THREAD_NAME_PREFIX + index.incrementAndGet());
    }

    /** 优雅关闭：先 shutdown 停止接收新任务，再等待在途任务完成，超时才强制关闭。 */
    private static void shutdownGracefully(ExecutorService service) throws InterruptedException {
        service.shutdown();
        if (!service.awaitTermination(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            service.shutdownNow();
        }
    }
}
