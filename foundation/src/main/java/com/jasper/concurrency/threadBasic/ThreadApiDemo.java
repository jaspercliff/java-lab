package com.jasper.concurrency.threadBasic;

/**
 * Thread 常见 API。
 *
 * <p>静态方法： currentThread()、sleep()、yield()、interrupted()、activeCount()。
 *
 * <p>实例方法： start()、run()、join()、interrupt()、isInterrupted()、setName()、 getState()、isAlive()、isDaemon()、setPriority()。
 *
 * <p>注意：stop()/suspend()/resume() 已废弃，不应使用。
 *
 * @author jasper
 * @since 2026-11-28
 */
public final class ThreadApiDemo {

    private static final String WORKER_NAME = "api-worker";
    private static final long WORK_MILLIS = 100L;

    private ThreadApiDemo() {}

    public static void main(String[] args) throws InterruptedException {
        demonstrateBasicApi();
        demonstrateSleepAndYield();
        demonstrateJoin();
        demonstrateInterrupt();
        demonstrateThreadProperties();
        demonstrateActiveCount();
    }

    /** 1. 线程基本 API：currentThread()、start()、run()。 */
    private static void demonstrateBasicApi() {
        System.out.println("\n========== 1. 线程基本 API ==========");

        Thread current = Thread.currentThread();

        System.out.printf("当前线程：%s%n", current.getName());

        Thread worker =
                new Thread(
                        () -> {
                            System.out.printf("执行任务的线程：%s%n", Thread.currentThread().getName());
                        },
                        WORKER_NAME);

        // start()：启动新线程，由 JVM 调用 run()
        worker.start();

        // run()：普通方法调用，不会创建新线程
        worker.run();

        try {
            // 让当前线程等待 worker 线程执行结束，然后再继续往下执行
            worker.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 2. sleep()、yield()。 */
    private static void demonstrateSleepAndYield() throws InterruptedException {
        System.out.println("\n========== 2. sleep() 和 yield() ==========");

        Thread worker =
                new Thread(
                        () -> {
                            for (int i = 0; i < 3; i++) {
                                System.out.printf("%s 执行第 %d 次%n", Thread.currentThread().getName(), i + 1);

                                // sleep()：让当前线程休眠指定时间
                                try {
                                    Thread.sleep(WORK_MILLIS);
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    return;
                                }

                                // yield()：提示调度器当前线程愿意让出 CPU
                                Thread.yield();
                            }
                        },
                        "sleep-worker");

        worker.start();
        worker.join();
    }

    /** 3. join()：等待指定线程执行结束。 */
    private static void demonstrateJoin() throws InterruptedException {
        System.out.println("\n========== 3. join() ==========");

        Thread worker =
                new Thread(
                        () -> {
                            try {
                                Thread.sleep(WORK_MILLIS);
                                System.out.println("子线程执行完毕");
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        },
                        "join-worker");

        worker.start();

        System.out.println("主线程等待子线程...");
        worker.join();

        System.out.println("子线程结束，主线程继续执行");
    }

    /** 4. interrupt()、isInterrupted()、interrupted()。 */
    private static void demonstrateInterrupt() throws InterruptedException {
        System.out.println("\n========== 4. interrupt() ==========");

        Thread worker =
                new Thread(
                        () -> {
                            while (!Thread.currentThread().isInterrupted()) {
                                // 模拟持续工作
                            }

                            System.out.println("工作线程检测到中断，准备退出");
                        },
                        "interrupt-worker");

        worker.start();

        // 等待工作线程启动，避免在线程启动前观察状态
        while (worker.getState() == Thread.State.NEW) {
            Thread.yield();
        }

        // interrupt()：设置目标线程的中断标记 如果线程没有检查中断标记，它仍然会继续执行
        worker.interrupt();

        // isInterrupted()：查询目标线程中断标记，不清除标记
        System.out.printf("目标线程中断标记：%b%n", worker.isInterrupted());

        worker.join();

        // 当前线程（主线程）的中断标记演示 设置为true
        Thread.currentThread().interrupt();

        // interrupted()：查询当前线程中断标记，并清除标记 true
        System.out.printf("调用 interrupted()：%b%n", Thread.interrupted());

        // isInterrupted()：再次查询  false
        System.out.printf("清除后中断标记：%b%n", Thread.currentThread().isInterrupted());

        Thread worker1 =
                new Thread(() -> {
                    try {
                        System.out.println("开始休眠");

                        Thread.sleep(10000);

                        System.out.println("休眠结束");
                    } catch (InterruptedException e) {
                        // 当线程处于 sleep()、wait()、join() 等可中断阻塞操作时，收到中断请求
                        // 阻塞操作被打断。
                        // 抛出 InterruptedException。
                        // 中断标记会被清除
                        System.out.println("线程休眠被中断");
                        System.out.println(Thread.currentThread().isInterrupted());
                    }
                });

        worker1.start();

        Thread.sleep(1000);

        worker1.interrupt();

        worker1.join();
    }

    /** 5. 线程属性：名称、优先级、状态、存活状态、守护线程。 */
    private static void demonstrateThreadProperties() throws InterruptedException {
        System.out.println("\n========== 5. 线程属性 ==========");

        Thread worker =
                new Thread(() -> {
                    try {
                        Thread.sleep(WORK_MILLIS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });

        // setName()：设置线程名称
        worker.setName("property-worker");

        // setPriority()：设置线程优先级
        worker.setPriority(Thread.NORM_PRIORITY);

        // setDaemon()：设置守护线程，必须在线程启动前调用
        worker.setDaemon(true);

        System.out.printf("启动前状态：%s%n", worker.getState());
        System.out.printf("线程名称：%s%n", worker.getName());
        System.out.printf("线程 ID：%d%n", worker.threadId());
        System.out.printf("线程优先级：%d%n", worker.getPriority());
        System.out.printf("是否守护线程：%b%n", worker.isDaemon());
        System.out.printf("是否存活：%b%n", worker.isAlive());

        worker.start();

        System.out.printf("启动后状态：%s%n", worker.getState());
        System.out.printf("是否存活：%b%n", worker.isAlive());

        worker.join();

        System.out.printf("结束后状态：%s%n", worker.getState());
        System.out.printf("是否存活：%b%n", worker.isAlive());
    }

    /** 6. activeCount()：获取当前线程组及其子线程组中的活跃线程数估计值。 */
    private static void demonstrateActiveCount() {
        System.out.println("\n========== 6. activeCount() ==========");

        System.out.printf("当前活跃线程数：%d%n", Thread.activeCount());
    }
}
