package com.jasper.concurrency.threadBasic;

/**
 * daemon 守护线程。
 *
 * <p>守护线程是服务线程：当 JVM 中只剩守护线程时，虚拟机可以退出，不会等待守护线程执行完毕。 典型应用：GC 线程、心跳监测、缓存清理等后台辅助任务。
 *
 * <p>关键规则：
 *
 * <ul>
 *   <li>必须在 start() 之前调用 setDaemon(true)，否则抛 IllegalThreadStateException。
 *   <li>守护线程不能用于执行必须完成的关键任务，因为 JVM 退出时不会等待其完成。
 *   <li>线程池默认使用非守护线程，需自定义 ThreadFactory。
 * </ul>
 *
 * @author jasper
 * @since 2026-11-28
 */
public final class DaemonThreadDemo {

    private static final long USER_WORK_MILLIS = 200L;
    private static final long DAEMON_LOOP_MILLIS = 100L;

    private DaemonThreadDemo() {}

    public static void main(String[] args) throws InterruptedException {
        Thread daemon = new Thread(DaemonThreadDemo::daemonLoop, "daemon-worker");

        // 必须在 start() 前设置
        daemon.setDaemon(true);
        daemon.start();

        System.out.printf("%s 是否守护线程：%b%n", daemon.getName(), daemon.isDaemon());

        Thread userThread =
                new Thread(
                        () -> {
                            try {
                                Thread.sleep(USER_WORK_MILLIS);
                                log("用户线程执行完毕，JVM 即将退出");
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        },
                        "user-worker");

        userThread.start();
        userThread.join();

        // 用户线程结束后，daemon 循环不会阻止 JVM 退出
    }

    private static void daemonLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            log("守护线程执行后台任务...");

            try {
                Thread.sleep(DAEMON_LOOP_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static void log(String message) {
        System.out.printf("[%s] %s%n", Thread.currentThread().getName(), message);
    }
}
