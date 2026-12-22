package com.jasper.concurrency.threadBasic;

/**
 * sleep()、yield()、join() 三大方法。
 *
 * <ul>
 *   <li>{@link Thread#sleep(long)}：当前线程休眠指定毫秒，进入 TIMED_WAITING，让出 CPU 但不释放锁；被中断会抛 InterruptedException。
 *   <li>{@link Thread#yield()}：提示调度器让出一次 CPU，回到 RUNNABLE，不保证生效，几乎不用于业务代码。
 *   <li>{@link Thread#join()}：当前线程等待目标线程执行结束，底层基于 wait() 实现，用于线程间顺序编排。
 * </ul>
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class SleepYieldJoinDemo {

    private static final String FORMAT_LOG = "[%s] %s%n";
    private static final long SLEEP_MILLIS = 300L;
    private static final int YIELD_TIMES = 3;

    private SleepYieldJoinDemo() {}

    public static void main(String[] args) throws InterruptedException {
        sleepDemo();
        yieldDemo();
        joinDemo();
    }

    /** sleep：休眠期间线程不占用 CPU，但持有monitor锁。 */
    private static void sleepDemo() throws InterruptedException {
        Thread thread =
                new Thread(
                        () -> {
                            log("sleep 线程开始");
                            try {
                                Thread.sleep(SLEEP_MILLIS);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            log("sleep 线程结束");
                        },
                        "sleep-worker");
        thread.start();
        thread.join();
    }

    /** yield：仅作演示，提示调度器让出 CPU，不保证效果。 */
    private static void yieldDemo() {
        Thread thread =
                new Thread(
                        () -> {
                            for (int i = 0; i < YIELD_TIMES; i++) {
                                log("yield 第 " + (i + 1) + " 次");
                                Thread.yield();
                            }
                        },
                        "yield-worker");
        thread.start();
    }

    /** join：主线程等待 worker 完成后才继续，保证先后顺序。 */
    private static void joinDemo() throws InterruptedException {
        Thread worker =
                new Thread(
                        () -> {
                            log("worker 开始长时间任务");
                            try {
                                Thread.sleep(SLEEP_MILLIS);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            log("worker 任务完成");
                        },
                        "join-worker");
        worker.start();
        log("主线程等待 worker");
        worker.join();
        log("主线程检测到 worker 已结束");
    }

    private static void log(String message) {
        System.out.printf(FORMAT_LOG, Thread.currentThread().getName(), message);
    }
}
