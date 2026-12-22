package com.jasper.concurrency.threadBasic;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;

/**
 * Java 线程的创建方式。
 *
 * <p>Java 中常见的线程创建和任务执行方式：
 *
 * <ol>
 *   <li>继承 Thread 类：重写 run() 方法，直接定义线程任务。
 *   <li>实现 Runnable 接口：将任务与线程解耦。
 *   <li>实现 Callable 接口：配合 FutureTask 获取异步任务返回值。
 *   <li>使用 ExecutorService：通过线程池管理和复用平台线程。
 *   <li>使用 CompletableFuture：实现异步任务执行和任务编排。
 *   <li>使用虚拟线程：Java 21 正式支持，适合大量并发阻塞型任务。
 * </ol>
 *
 * <p>注意：
 *
 * <ul>
 *   <li>Thread、Runnable、Callable 描述线程或任务的不同角色。
 *   <li>ExecutorService 和 CompletableFuture 提供更高级的任务执行与编排能力。
 *   <li>虚拟线程是 Java 21 提供的轻量级线程实现。
 * </ul>
 *
 * @author jasper
 * @since 2026-11-28
 */
public final class CreateThreadDemo {

    private static final String THREAD_NAME_PREFIX = "create-demo-";
    private static final String RUN_LOG = "%s 正在执行%n";
    private static final int TASK_ARGUMENT = 20;
    private static final int TASK_ADDEND = 22;

    private CreateThreadDemo() {}

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // 方式一：继承 Thread
        inheritThread();

        // 方式二：实现 Runnable
        implementRunnable();

        // 方式三：Callable + FutureTask
        callableWithFutureTask();

        // 方式四：使用线程池
        useThreadPool();

        // 方式五：使用 CompletableFuture
        useCompletableFuture();

        // 方式六：使用虚拟线程
        useVirtualThread();
    }

    /**
     * 方式一：继承 Thread 类。
     *
     * <p>重写 run() 方法定义线程执行的任务，通过 start() 启动线程。
     *
     * <p>缺点：
     *
     * <ul>
     *   <li>Java 是单继承，继承 Thread 后无法再继承其他类。
     *   <li>线程和任务耦合，不利于任务复用。
     * </ul>
     */
    private static void inheritThread() throws InterruptedException {
        Thread thread =
                new Thread(THREAD_NAME_PREFIX + "extend") {
                    @Override
                    public void run() {
                        System.out.printf(RUN_LOG, Thread.currentThread().getName());
                    }
                };

        thread.start();

        // 等待子线程执行完成
        thread.join();
    }

    /**
     * 方式二：实现 Runnable 接口。
     *
     * <p>Runnable 用于定义一个无返回值的任务，通过 Thread 构造方法交给线程执行。
     *
     * <p>优点：
     *
     * <ul>
     *   <li>任务与线程解耦。
     *   <li>不受 Java 单继承限制。
     *   <li>可以使用 Lambda 表达式简化代码。
     * </ul>
     *
     * <p>局限：run() 没有返回值，也不能直接声明抛出受检异常。
     */
    private static void implementRunnable() throws InterruptedException {
        Runnable task = () -> System.out.printf(RUN_LOG, Thread.currentThread().getName());

        Thread thread = new Thread(task, THREAD_NAME_PREFIX + "runnable");

        thread.start();

        thread.join();
    }

    /**
     * 方式三：实现 Callable，配合 FutureTask 获取任务返回值。
     *
     * <p>Callable 与 Runnable 的主要区别：
     *
     * <ul>
     *   <li>Callable.call() 可以有返回值。
     *   <li>Callable.call() 可以抛出受检异常。
     * </ul>
     *
     * <p>FutureTask 同时实现 Runnable 和 Future 接口：
     *
     * <ul>
     *   <li>作为 Runnable，可以交给 Thread 执行。
     *   <li>作为 Future，可以通过 get() 获取执行结果。
     * </ul>
     *
     * <p>注意：get() 会阻塞当前线程，直到任务执行完成。
     */
    private static void callableWithFutureTask() throws InterruptedException, ExecutionException {

        Callable<Integer> callable =
                () -> {
                    System.out.printf(RUN_LOG, Thread.currentThread().getName());
                    return TASK_ARGUMENT + TASK_ADDEND;
                };

        FutureTask<Integer> futureTask = new FutureTask<>(callable);

        Thread thread = new Thread(futureTask, THREAD_NAME_PREFIX + "callable");

        thread.start();

        // 阻塞等待任务完成，获取返回值
        System.out.printf("Callable 计算结果：%d%n", futureTask.get());
    }

    /**
     * 方式四：使用 ExecutorService 线程池。
     *
     * <p>ExecutorService 将任务提交与线程管理分离。
     *
     * <p>线程池的主要优势：
     *
     * <ul>
     *   <li>复用平台线程，减少频繁创建和销毁线程的开销。
     *   <li>控制线程数量和并发执行规模。
     *   <li>统一管理任务提交、执行和关闭。
     * </ul>
     *
     * <p>实际生产开发中，可以使用 ThreadPoolExecutor 自定义线程池参数。
     */
    private static void useThreadPool() throws InterruptedException, ExecutionException {

        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            Integer result =
                    executor.submit(
                                    () -> {
                                        System.out.printf(RUN_LOG, Thread.currentThread().getName());
                                        return TASK_ARGUMENT + TASK_ADDEND;
                                    })
                            .get();

            System.out.printf("线程池任务结果：%d%n", result);
        } finally {
            // 不再接收新任务，等待已经提交的任务执行完成
            executor.shutdown();
        }
    }

    /**
     * 方式五：使用 CompletableFuture 实现异步任务编排。
     *
     * <p>CompletableFuture 实现了 Future 和 CompletionStage 接口。
     *
     * <p>主要特点：
     *
     * <ul>
     *   <li>supplyAsync()：异步执行有返回值的任务。
     *   <li>thenApply()：接收上一个阶段的结果并进行转换。
     *   <li>thenAccept()：接收上一个阶段的结果并消费，不返回结果。
     *   <li>join()：等待整个异步任务链执行完成。
     * </ul>
     *
     * <p>默认情况下，supplyAsync() 使用 ForkJoinPool.commonPool() 执行任务。
     *
     * <p>也可以通过 supplyAsync(Supplier, Executor) 指定自定义线程池。
     */
    private static void useCompletableFuture() {

        CompletableFuture<Integer> future =
                CompletableFuture.supplyAsync(() -> {
                    System.out.printf("CompletableFuture 执行线程：%s%n", Thread.currentThread().getName());

                    return 100;
                });

        // thenApply：接收上一个阶段的结果，转换后返回新的结果
        CompletableFuture<Integer> nextFuture = future.thenApply(result -> result + 200);

        // thenAccept：消费上一个阶段的结果，不再返回结果
        CompletableFuture<Void> resultFuture =
                nextFuture.thenAccept(result -> System.out.printf("CompletableFuture 计算结果：%d%n", result));

        // 等待整个异步任务链执行完成
        resultFuture.join();
    }

    /**
     * 方式六：使用 Java 21 虚拟线程。
     *
     * <p>虚拟线程是 JVM 管理的轻量级线程，与传统平台线程不同。
     *
     * <p>主要特点：
     *
     * <ul>
     *   <li>创建成本低，可以创建大量虚拟线程。
     *   <li>由 JVM 调度，不需要为每个虚拟线程分配一个独立的操作系统线程。
     *   <li>适合大量并发阻塞型任务，例如网络 IO、数据库访问。
     *   <li>不适合通过增加线程数量来提升 CPU 密集型任务的计算能力。
     * </ul>
     *
     * <p>Java 21 提供了两种常见使用方式：
     *
     * <ul>
     *   <li>Thread.ofVirtual()：直接创建并启动虚拟线程。
     *   <li>newVirtualThreadPerTaskExecutor()：为每个提交的任务创建一个虚拟线程。
     * </ul>
     */
    private static void useVirtualThread() throws InterruptedException {

        // 方式 6.1：直接创建并启动一个虚拟线程
        Thread virtualThread =
                Thread.ofVirtual()
                        .name(THREAD_NAME_PREFIX + "virtual")
                        .start(() -> {
                            System.out.printf(
                                    "虚拟线程执行：%s，是否虚拟线程：%s%n",
                                    Thread.currentThread().getName(), Thread.currentThread().isVirtual());
                        });

        // 等待虚拟线程执行完成
        virtualThread.join();

        // 方式 6.2：使用虚拟线程执行器
        // 每提交一个任务，就创建一个新的虚拟线程
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            executor.submit(() -> {
                System.out.printf(
                        "虚拟线程执行器：%s，是否虚拟线程：%s%n", Thread.currentThread().getName(), Thread.currentThread().isVirtual());
            });
        }
        // try-with-resources 关闭执行器，并等待已提交任务完成
    }
}
