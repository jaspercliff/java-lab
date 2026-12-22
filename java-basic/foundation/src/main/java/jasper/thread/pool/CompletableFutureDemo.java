package jasper.thread.pool;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * 【第六阶段 · 线程池】CompletableFuture 的异步编排。
 *
 * <p>{@link CompletableFuture} 实现了 Future 与 CompletionStage，把"阻塞取结果"升级为"结果到达后自动触发下一步"。
 * <p>supplyAsync/runAsync 启动异步阶段；thenApply 转换结果、thenAccept 消费结果；
 * exceptionally 提供异常兜底；allOf 等待全部完成、anyOf 取最先完成者。
 * <p>本例为每个异步阶段显式传入自定义线程池，避免默认 ForkJoinPool.commonPool() 带来的资源不可控，
 * 并在 main 结束时统一优雅关闭。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class CompletableFutureDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "CompletableFuture 链式编排演示";
    private static final String SECTION_CHAIN = "① supplyAsync → thenApply → thenAccept：有返回值的链式编排";
    private static final String SECTION_RUN = "② runAsync → thenRun：无返回值的异步任务";
    private static final String SECTION_EXCEPTIONALLY = "③ exceptionally：异常兜底，避免整条链失败";
    private static final String SECTION_ALL_OF = "④ allOf：等待全部完成，再统一收集结果";
    private static final String SECTION_ANY_OF = "⑤ anyOf：取最先完成阶段的结果";
    private static final String THREAD_NAME_PREFIX = "cf-demo-";
    private static final String FORMAT_CHAIN = "  链式结果：%d%n";
    private static final String FORMAT_ACCEPT = "  thenAccept 消费结果：%d%n";
    private static final String FORMAT_RUN = "  runAsync → thenRun 完成（无返回值）";
    private static final String FORMAT_EXCEPTIONALLY = "  exceptionally 兜底结果：%s%n";
    private static final String FORMAT_ALL = "  allOf 收集结果：%s%n";
    private static final String FORMAT_ANY = "  anyOf 最先完成：%s%n";
    private static final String FALLBACK = "fallback-value";
    private static final String ERROR_MESSAGE = "supplyAsync 故意抛出的异常";
    private static final String FAST_LABEL = "fast";
    private static final String SLOW_LABEL = "slow";
    private static final int POOL_SIZE = 4;
    private static final int BASE_VALUE = 10;
    private static final int MULTIPLIER = 2;
    private static final int TASK_COUNT = 3;
    private static final long FAST_MILLIS = 50L;
    private static final long SLOW_MILLIS = 200L;
    private static final long AWAIT_TIMEOUT_SECONDS = 10L;

    private CompletableFutureDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE, createThreadFactory());
        try {
            demonstrateChain(pool);
            demonstrateRunAsync(pool);
            demonstrateExceptionally(pool);
            demonstrateAllOf(pool);
            demonstrateAnyOf(pool);
        } finally {
            // 各段已 join 终结阶段，回调全部结束后再关闭，避免回调被拒绝
            shutdownGracefully(pool);
        }
    }

    /** thenApply 在前一阶段结果上做转换，thenAccept 只消费结果不再产生新值。 */
    private static void demonstrateChain(ExecutorService pool) {
        System.out.println(SECTION_CHAIN);
        CompletableFuture<Integer> transformed = CompletableFuture
                .supplyAsync(() -> BASE_VALUE, pool)
                .thenApply(value -> value * MULTIPLIER);
        CompletableFuture<Void> terminal = transformed.thenAccept(
                value -> System.out.printf(FORMAT_ACCEPT, value));
        terminal.join();
        System.out.printf(FORMAT_CHAIN, transformed.join());
    }

    /** runAsync 无返回值，适合纯副作用任务；thenRun 在其完成后执行。 */
    private static void demonstrateRunAsync(ExecutorService pool) {
        System.out.println(SECTION_RUN);
        CompletableFuture<Void> terminal = CompletableFuture
                .runAsync(() -> {
                    // 无返回值的后台任务
                }, pool)
                .thenRun(() -> System.out.println(FORMAT_RUN));
        terminal.join();
    }

    /** 供应链任一阶段抛异常时，exceptionally 提供降级值，后续阶段仍可继续。 */
    private static void demonstrateExceptionally(ExecutorService pool) {
        System.out.println(SECTION_EXCEPTIONALLY);
        Supplier<String> failing = () -> {
            throw new IllegalStateException(ERROR_MESSAGE);
        };
        String result = CompletableFuture.supplyAsync(failing, pool)
                .exceptionally(ex -> FALLBACK)
                .join();
        System.out.printf(FORMAT_EXCEPTIONALLY, result);
    }

    /** allOf 本身结果为 Void，需要逐个子 Future#join 收集各自结果。 */
    private static void demonstrateAllOf(ExecutorService pool) {
        System.out.println(SECTION_ALL_OF);
        List<CompletableFuture<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < TASK_COUNT; i++) {
            final int index = i;
            futures.add(CompletableFuture.supplyAsync(() -> index * MULTIPLIER, pool));
        }
        CompletableFuture<Void> all = CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
        all.thenRun(() -> {
            List<Integer> results = futures.stream().map(CompletableFuture::join).toList();
            System.out.printf(FORMAT_ALL, results);
        }).join();
    }

    /** anyOf 在任意一个阶段完成时触发，适合"多路竞速取最快结果"的场景。 */
    private static void demonstrateAnyOf(ExecutorService pool) {
        System.out.println(SECTION_ANY_OF);
        CompletableFuture<String> fast = CompletableFuture.supplyAsync(() -> {
            sleepQuietly(FAST_MILLIS);
            return FAST_LABEL;
        }, pool);
        CompletableFuture<String> slow = CompletableFuture.supplyAsync(() -> {
            sleepQuietly(SLOW_MILLIS);
            return SLOW_LABEL;
        }, pool);
        CompletableFuture.anyOf(fast, slow)
                .thenAccept(winner -> System.out.printf(FORMAT_ANY, winner))
                .join();
    }

    private static void sleepQuietly(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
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
