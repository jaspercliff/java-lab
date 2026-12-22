package jasper.thread.lock;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 【第四阶段 · 锁机制】ReentrantLock 的加锁方式与正确释放。
 *
 * <p>ReentrantLock 是基于 AQS 的可重入互斥锁，相比 synchronized 更加灵活：
 * <ul>
 *     <li>{@code lock()}：阻塞式获取锁，⚠️ 必须在 finally 中 unlock()，否则异常时锁无法释放。</li>
 *     <li>{@code tryLock()}：立即尝试获取锁，成功返回 true，失败返回 false，不阻塞。</li>
 *     <li>{@code tryLock(timeout, unit)}：限时等待，超时返回 false，避免永久阻塞。</li>
 *     <li>{@code lockInterruptibly()}：等待锁期间可响应中断，抛 InterruptedException。</li>
 * </ul>
 *
 * <p>⚠️ 核心纪律：lock()/lockInterruptibly() 获取锁后必须在 finally 中 unlock()；
 * tryLock() 成功返回 true 时也需要 unlock()，失败则不能 unlock()。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ReentrantLockDemo {

    private static final ReentrantLock LOCK = new ReentrantLock();
    private static final long HOLD_MILLIS = 1_500L;
    private static final long TIMEOUT_SECONDS = 1L;
    private static final long OBSERVE_MILLIS = 200L;
    private static final String NAME_HOLDER = "lock-holder";
    private static final String NAME_INTERRUPTED = "lock-interrupted";
    private static final String LABEL_LOCK_UNLOCK = "① lock/unlock + finally";
    private static final String LABEL_TRY_LOCK = "② tryLock()";
    private static final String LABEL_TRY_TIMEOUT = "③ tryLock(timeout)";
    private static final String LABEL_INTERRUPTIBLE = "④ lockInterruptibly()";
    private static final String FORMAT_SECTION = "%s%n";
    private static final String FORMAT_RESULT = "%s：%s%n";
    private static final String MSG_ACQUIRED = "获得锁，执行临界区";
    private static final String MSG_RELEASED = "finally 释放锁";
    private static final String MSG_TRY_IMMEDIATE_FAIL = "锁被占用，tryLock() 立即返回 false";
    private static final String MSG_TRY_TIMEOUT_FAIL = "等待超时，tryLock(timeout) 返回 false";
    private static final String MSG_INTERRUPTIBLE_WAIT = "正在 lockInterruptibly() 等待锁";
    private static final String MSG_INTERRUPTIBLE_GOT = "成功获得可中断锁";
    private static final String MSG_INTERRUPTIBLE_OUT = "等待锁期间被中断，放弃获取锁";

    private ReentrantLockDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printSection(LABEL_LOCK_UNLOCK);
        demonstrateLockUnlock();

        printSection(LABEL_TRY_LOCK);
        demonstrateTryLock();

        printSection(LABEL_TRY_TIMEOUT);
        demonstrateTryLockTimeout();

        printSection(LABEL_INTERRUPTIBLE);
        demonstrateInterruptible();
    }

    /** ① 标准范式：lock() 后必须在 finally 中 unlock()，保证异常时锁也能释放。 */
    private static void demonstrateLockUnlock() throws InterruptedException {
        Thread holder = new Thread(() -> {
            LOCK.lock();
            try {
                System.out.printf(FORMAT_RESULT, LABEL_LOCK_UNLOCK, MSG_ACQUIRED);
                Thread.sleep(HOLD_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                LOCK.unlock();
                System.out.printf(FORMAT_RESULT, LABEL_LOCK_UNLOCK, MSG_RELEASED);
            }
        }, NAME_HOLDER);
        holder.start();
        holder.join();
    }

    /** ② tryLock()：锁被占用时立即返回 false，不阻塞当前线程。 */
    private static void demonstrateTryLock() throws InterruptedException {
        Thread holder = startHoldingThread();
        Thread.sleep(OBSERVE_MILLIS);

        boolean acquired = LOCK.tryLock();
        System.out.printf(FORMAT_RESULT, LABEL_TRY_LOCK, acquired ? MSG_ACQUIRED : MSG_TRY_IMMEDIATE_FAIL);
        if (acquired) {
            LOCK.unlock();
        }
        holder.join();
    }

    /** ③ tryLock(timeout)：限时等待，持有时间超过超时时间则获取失败。 */
    private static void demonstrateTryLockTimeout() throws InterruptedException {
        Thread holder = startHoldingThread();
        Thread.sleep(OBSERVE_MILLIS);

        boolean acquired = LOCK.tryLock(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        System.out.printf(FORMAT_RESULT, LABEL_TRY_TIMEOUT, acquired ? MSG_ACQUIRED : MSG_TRY_TIMEOUT_FAIL);
        if (acquired) {
            LOCK.unlock();
        }
        holder.join();
    }

    /** ④ lockInterruptibly()：等待锁期间被中断，可立即放弃等待。 */
    private static void demonstrateInterruptible() throws InterruptedException {
        Thread holder = startHoldingThread();
        Thread waiter = new Thread(() -> {
            System.out.printf(FORMAT_RESULT, LABEL_INTERRUPTIBLE, MSG_INTERRUPTIBLE_WAIT);
            try {
                LOCK.lockInterruptibly();
                try {
                    System.out.printf(FORMAT_RESULT, LABEL_INTERRUPTIBLE, MSG_INTERRUPTIBLE_GOT);
                } finally {
                    LOCK.unlock();
                }
            } catch (InterruptedException e) {
                System.out.printf(FORMAT_RESULT, LABEL_INTERRUPTIBLE, MSG_INTERRUPTIBLE_OUT);
                Thread.currentThread().interrupt();
            }
        }, NAME_INTERRUPTED);

        waiter.start();
        Thread.sleep(OBSERVE_MILLIS);
        waiter.interrupt();
        waiter.join();
        holder.join();
    }

    /** 启动一个持有锁 HOLD_MILLIS 的线程，用于制造锁竞争。 */
    private static Thread startHoldingThread() {
        Thread holder = new Thread(() -> {
            LOCK.lock();
            try {
                Thread.sleep(HOLD_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                LOCK.unlock();
            }
        }, NAME_HOLDER);
        holder.start();
        return holder;
    }

    private static void printSection(String label) {
        System.out.printf(FORMAT_SECTION, label);
    }
}
