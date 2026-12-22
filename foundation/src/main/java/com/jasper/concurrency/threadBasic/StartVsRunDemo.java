package com.jasper.concurrency.threadBasic;

/**
 * start() 与 run() 的区别。
 *
 * <p>核心结论：
 *
 * <ul>
 *   <li>start()：启动一个新线程，JVM 会自动回调 run()，是真正的多线程执行。
 *   <li>run()：只是普通方法调用，仍在当前线程中同步执行，不会开启新线程。
 * </ul>
 *
 * <p>另外 start() 不能被调用两次，第二次会抛 IllegalThreadStateException。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class StartVsRunDemo {

    private static final String SEPARATOR = "----";
    private static final String FORMAT_LOG = "%s 执行，当前线程=%s%n";
    private static final String DIRECT_RUN_TITLE = "直接调用 run()（同步执行）";
    private static final String START_TITLE = "调用 start()（异步执行）";

    private StartVsRunDemo() {}

    public static void main(String[] args) throws InterruptedException {
        Task task = new Task();

        System.out.println(DIRECT_RUN_TITLE);
        task.run();
        task.run();
        System.out.println("直接调用结束");

        System.out.println(SEPARATOR);
        System.out.println(START_TITLE);
        Thread thread = new Thread(task::run, "start-worker");
        thread.start();
        System.out.println("start() 返回，主线程继续");
        thread.join();

        // 重复 start 会抛异常， demonstrating 线程不能重复启动
        try {
            thread.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("重复 start() 抛出：" + e.getClass().getSimpleName());
        }
    }

    private static final class Task {
        private void run() {
            System.out.printf(FORMAT_LOG, "任务", Thread.currentThread().getName());
        }
    }
}
