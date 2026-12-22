package jasper.thread.lock;

import java.util.concurrent.locks.ReentrantLock;

/**
 * 【第四阶段 · 锁机制】可重入锁（Reentrancy）。
 *
 * <p><b>可重入</b>：同一个线程已经持有锁时，再次进入同一把锁的代码块不会发生死锁，而是直接进入。
 * 若不可重入，外层方法持锁后调用内层方法会再次请求同一把锁，从而自我阻塞。
 * <ul>
 *     <li><b>synchronized</b>：可重入由 JVM 的 Monitor 实现，每进入一次计数器 +1，退出一次 -1，归零才释放。</li>
 *     <li><b>ReentrantLock</b>：可重入由 AQS 的 state 实现，通过 {@code getHoldCount()} 可观察重入次数。</li>
 * </ul>
 *
 * <p>本例让外层方法持锁后调用同样持锁的内层方法：若能顺利执行完毕且计数为 2，即证明可重入。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ReentrancyDemo {

    private static final ReentrantLock LOCK = new ReentrantLock();
    private static final String LABEL_SYNC_OUTER = "synchronized 外层方法";
    private static final String LABEL_SYNC_INNER = "synchronized 内层方法";
    private static final String LABEL_LOCK_OUTER = "ReentrantLock 外层方法";
    private static final String LABEL_LOCK_INNER = "ReentrantLock 内层方法";
    private static final String FORMAT_ENTER = "%s：进入，重入计数=%d%n";

    private int syncCount;

    private ReentrancyDemo() {
    }

    public static void main(String[] args) {
        ReentrancyDemo demo = new ReentrancyDemo();
        demo.syncOuter();
        lockOuter();
    }

    /** synchronized 外层：锁 this，调用同样锁 this 的内层方法。 */
    private synchronized void syncOuter() {
        syncCount++;
        System.out.printf(FORMAT_ENTER, LABEL_SYNC_OUTER, syncCount);
        syncInner();
    }

    /** synchronized 内层：同一线程重入 this 锁，不会死锁。 */
    private synchronized void syncInner() {
        syncCount++;
        System.out.printf(FORMAT_ENTER, LABEL_SYNC_INNER, syncCount);
    }

    /** ReentrantLock 外层：持锁后调用同样需要该锁的内层方法。 */
    private static void lockOuter() {
        LOCK.lock();
        try {
            System.out.printf(FORMAT_ENTER, LABEL_LOCK_OUTER, LOCK.getHoldCount());
            lockInner();
        } finally {
            LOCK.unlock();
        }
    }

    /** ReentrantLock 内层：重入同一把锁，getHoldCount() 变为 2。 */
    private static void lockInner() {
        LOCK.lock();
        try {
            System.out.printf(FORMAT_ENTER, LABEL_LOCK_INNER, LOCK.getHoldCount());
        } finally {
            LOCK.unlock();
        }
    }
}
