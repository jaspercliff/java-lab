package jasper.thread.advanced;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 【第八阶段 · 高级并发与 JVM】死锁检测与规避。
 *
 * <p>死锁产生的<b>四个必要条件</b>（缺一不可）：
 * <ol>
 *     <li><b>互斥</b>：资源一次只能被一个线程占用。</li>
 *     <li><b>请求保持</b>：线程已持有至少一个资源，又去请求新资源，且不释放已持有的。</li>
 *     <li><b>不可剥夺</b>：线程已获得的资源不能被强行抢占，只能主动释放。</li>
 *     <li><b>循环等待</b>：存在一个线程—资源的环形等待链（T1 等 T2 的锁，T2 等 T1 的锁）。</li>
 * </ol>
 * <p>检测：用 {@link ThreadMXBean#findDeadlockedThreads()}（等价 findDeadlocks，可检测监视器与可拥有同步器环）
 * 找出死锁线程 ID，再用 {@code getThreadInfo(ids, true, true)} 查看各自"等待的锁"与"持锁线程"，还原等待环；
 * 命令行可用 {@code jstack <pid>}（输出中直接有 "Found one Java-level deadlock"）。
 * <p>规避思路：按固定顺序加锁（破坏循环等待）、用 {@code tryLock(timeout)} 超时放弃（破坏请求保持）、
 * 缩小锁粒度、避免持锁调用外部代码。
 * <p><b>关于退出</b>：第一部分的死锁线程被设为<b>守护线程</b>，它们虽永久阻塞，但 JVM 在只剩守护线程时会正常退出；
 * 想用外部工具观察，可在运行时执行 {@code jstack <pid>} 或 {@code jcmd <pid> Thread.print}。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class DeadlockDetectDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "死锁检测与规避";
    private static final String SUBTITLE_DEADLOCK = "1) 制造死锁并用 ThreadMXBean 检测";
    private static final String SUBTITLE_ORDER = "2) 规避一：按序加锁（破坏循环等待）";
    private static final String SUBTITLE_TIMEOUT = "3) 规避二：tryLock 超时（破坏请求保持）";
    private static final String DEADLOCK_THREAD_A = "deadlock-A";
    private static final String DEADLOCK_THREAD_B = "deadlock-B";
    private static final String ORDERED_THREAD_A = "ordered-A";
    private static final String ORDERED_THREAD_B = "ordered-B";
    private static final String TIMEOUT_HOLDER = "timeout-holder";
    private static final String LABEL_DEADLOCK_COUNT = "检测到死锁线程数";
    private static final String LABEL_DEADLOCK_THREAD = "死锁线程";
    private static final String LABEL_WAITING_LOCK = "等待的锁";
    private static final String LABEL_LOCK_OWNER = "持锁线程";
    private static final String LABEL_ORDER_RESULT = "按序加锁结果";
    private static final String LABEL_TIMEOUT_RESULT = "tryLock 结果";
    private static final String RESULT_SUCCESS = "成功获取锁";
    private static final String RESULT_TIMEOUT = "超时放弃，未发生死锁";
    private static final String RESULT_ORDER_DONE = "两个线程均完成，无死锁";
    private static final String NO_OWNER = "<无>";
    private static final String FORMAT_TITLE = "%n%s%n%s%n%s%n";
    private static final String FORMAT_SUBTITLE = "%n%s%n";
    private static final String FORMAT_STRING_LONG = "%s：%d%n";
    private static final String FORMAT_THREAD_LINE = "%s | id=%d | state=%s%n";
    private static final String FORMAT_STRING_STRING = "%s：%s%n";
    private static final String FORMAT_STRING_STRING_INDENT = "  %s：%s%n";

    private static final long DEADLOCK_FORM_MILLIS = 200L;
    private static final long CROSS_LOCK_DELAY_MILLIS = 50L;
    private static final long TRY_LOCK_TIMEOUT_MILLIS = 300L;
    private static final long TIMEOUT_HOLD_MILLIS = 1_000L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private static final Object DEADLOCK_LOCK_A = new Object();
    private static final Object DEADLOCK_LOCK_B = new Object();
    private static final Object ORDER_LOCK_A = new Object();
    private static final Object ORDER_LOCK_B = new Object();
    private static final ReentrantLock TIMEOUT_LOCK = new ReentrantLock();

    private DeadlockDetectDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf(FORMAT_TITLE, SEPARATOR, TITLE, SEPARATOR);
        detectDeadlock();
        avoidByOrdering();
        avoidByTimeout();
    }

    /** 两个线程以相反顺序抢两把锁，形成死锁，再用 ThreadMXBean 检测并还原等待环。 */
    private static void detectDeadlock() throws InterruptedException {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_DEADLOCK);
        Thread threadA = new Thread(
                () -> lockThenLock(DEADLOCK_LOCK_A, DEADLOCK_LOCK_B), DEADLOCK_THREAD_A);
        Thread threadB = new Thread(
                () -> lockThenLock(DEADLOCK_LOCK_B, DEADLOCK_LOCK_A), DEADLOCK_THREAD_B);
        // 守护线程：死锁后 JVM 仍能正常退出，不泄漏"无法结束"的非守护线程
        threadA.setDaemon(true);
        threadB.setDaemon(true);
        threadA.start();
        threadB.start();

        // 留时间让两线程各持一把锁并进入相互等待
        Thread.sleep(DEADLOCK_FORM_MILLIS);

        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] deadlockedThreads = bean.findDeadlockedThreads();
        System.out.printf(FORMAT_STRING_LONG, LABEL_DEADLOCK_COUNT, deadlockedThreads.length);
        // getThreadInfo 的重载接收 long[]，一次性拿到全部死锁线程的锁信息
        for (ThreadInfo info : bean.getThreadInfo(deadlockedThreads, true, true)) {
            if (info == null) {
                continue;
            }
            System.out.printf(FORMAT_THREAD_LINE, info.getThreadName(), info.getThreadId(), info.getThreadState());
            System.out.printf(FORMAT_STRING_STRING_INDENT, LABEL_WAITING_LOCK, info.getLockName());
            System.out.printf(FORMAT_STRING_STRING_INDENT, LABEL_LOCK_OWNER,
                    info.getLockOwnerName() == null ? NO_OWNER : info.getLockOwnerName());
        }
        // 不 join 这两个守护线程：它们永久阻塞是演示目的，JVM 退出时自动结束
    }

    /** 规避一：所有线程都按同一全局顺序获取锁，破坏循环等待。 */
    private static void avoidByOrdering() {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_ORDER);
        Thread threadA = new Thread(
                () -> lockThenLock(ORDER_LOCK_A, ORDER_LOCK_B), ORDERED_THREAD_A);
        Thread threadB = new Thread(
                () -> lockThenLock(ORDER_LOCK_A, ORDER_LOCK_B), ORDERED_THREAD_B);
        threadA.start();
        threadB.start();
        joinQuietly(threadA);
        joinQuietly(threadB);
        System.out.printf(FORMAT_STRING_STRING, LABEL_ORDER_RESULT, RESULT_ORDER_DONE);
    }

    /** 规避二：用 tryLock 限时尝试，拿不到就放弃，不无限期持有已有锁。 */
    private static void avoidByTimeout() throws InterruptedException {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_TIMEOUT);
        Thread holder = new Thread(DeadlockDetectDemo::holdTimeoutLock, TIMEOUT_HOLDER);
        holder.setDaemon(true);
        holder.start();

        // 确保 holder 已持有锁
        Thread.sleep(DEADLOCK_FORM_MILLIS);
        boolean acquired = TIMEOUT_LOCK.tryLock(TRY_LOCK_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
        if (acquired) {
            try {
                System.out.printf(FORMAT_STRING_STRING, LABEL_TIMEOUT_RESULT, RESULT_SUCCESS);
            } finally {
                TIMEOUT_LOCK.unlock();
            }
        } else {
            System.out.printf(FORMAT_STRING_STRING, LABEL_TIMEOUT_RESULT, RESULT_TIMEOUT);
        }
        joinQuietly(holder);
    }

    /** 先拿第一把锁，短暂停顿后再拿第二把锁；两线程以相反顺序调用即形成死锁。 */
    private static void lockThenLock(Object first, Object second) {
        synchronized (first) {
            sleepQuietly(CROSS_LOCK_DELAY_MILLIS);
            synchronized (second) {
                // 进入临界区后立即结束
            }
        }
    }

    /** 长时间持有 TIMEOUT_LOCK，让主线程的 tryLock 超时。 */
    private static void holdTimeoutLock() {
        TIMEOUT_LOCK.lock();
        try {
            sleepQuietly(TIMEOUT_HOLD_MILLIS);
        } finally {
            TIMEOUT_LOCK.unlock();
        }
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void joinQuietly(Thread thread) {
        try {
            thread.join(JOIN_TIMEOUT_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
