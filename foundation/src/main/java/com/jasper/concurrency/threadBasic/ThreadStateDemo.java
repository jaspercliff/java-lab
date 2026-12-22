package com.jasper.concurrency.threadBasic;

import java.util.concurrent.locks.LockSupport;

/**
 * 【第一阶段 · 入门基础】线程生命周期与状态转换。
 *
 * <p>{@link Thread.State} 定义了 6 种状态，本类逐一演示如何进入每种状态：
 *
 * <pre>
 *   NEW ──start()──▶ RUNNABLE ──synchronized 竞争──▶ BLOCKED
 *                      │  │
 *                      │  └──wait()/join()/park()──▶ WAITING
 *                      │  └──sleep()/wait(timeout)──▶ TIMED_WAITING
 *                      └──run() 结束──▶ TERMINATED
 * </pre>
 *
 * <p>易混点：BLOCKED 是等待「对象监视器锁」；WAITING/TIMED_WAITING 是主动等待「某个条件」。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ThreadStateDemo {

    private static final Object LOCK = new Object();

    private ThreadStateDemo() {}

    public static void main(String[] args) throws InterruptedException {
        newState();
        runnableAndTimedWaiting();
        blockedState();
        waitingState();
        terminatedState();
    }

    /** NEW：线程对象已创建但尚未 start()。 */
    private static void newState() {
        Thread thread = new Thread(() -> {});
        print("NEW", thread.getState());
    }

    /** RUNNABLE 与 TIMED_WAITING：sleep 一段时间进入限时等待。 */
    private static void runnableAndTimedWaiting() throws InterruptedException {
        Thread thread =
                new Thread(
                        () -> {
                            try {
                                Thread.sleep(5_000L);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        },
                        "sleep-worker");
        thread.start();
        print("RUNNABLE", thread.getState());
        Thread.sleep(50L);
        print("TIMED_WAITING", thread.getState());
        thread.interrupt();
        thread.join();
    }

    /** BLOCKED：竞争 synchronized 监视器锁失败。 */
    private static void blockedState() throws InterruptedException {
        Thread lockHolder =
                new Thread(
                        () -> {
                            synchronized (LOCK) {
                                LockSupport.parkNanos(5_000L * 1_000_000L);
                            }
                        },
                        "state-lock-holder");
        lockHolder.start();

        Thread contender =
                new Thread(
                        () -> {
                            synchronized (LOCK) {
                                // 拿到锁后立即结束
                            }
                        },
                        "state-lock-contender");
        contender.start();
        Thread.sleep(50L);
        print("BLOCKED", contender.getState());
        lockHolder.interrupt();
        lockHolder.join();
        contender.join();
    }

    /** WAITING：调用 wait() 后无限期等待被唤醒。 */
    private static void waitingState() throws InterruptedException {
        Thread waiter =
                new Thread(
                        () -> {
                            synchronized (LOCK) {
                                try {
                                    LOCK.wait();
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            }
                        },
                        "wait-worker");
        waiter.start();
        Thread.sleep(50L);
        print("WAITING", waiter.getState());
        synchronized (LOCK) {
            LOCK.notifyAll();
        }
        waiter.join();
    }

    /** TERMINATED：run() 执行结束后线程终止。 */
    private static void terminatedState() throws InterruptedException {
        Thread thread = new Thread(() -> {}, "done-worker");
        thread.start();
        thread.join();
        print("TERMINATED", thread.getState());
    }

    private static void print(String expected, Thread.State actual) {
        System.out.printf("%-16s -> %s%n", expected, actual);
    }
}
