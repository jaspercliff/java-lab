package jasper.thread.advanced;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

/**
 * 【第八阶段 · 高级并发与 JVM】线程转储（Thread Dump）与状态分析。
 *
 * <p>线程转储是某一时刻所有线程状态的快照，常用于排查死锁、CPU 飙高、线程堆积。
 * <ul>
 *     <li>命令行获取：{@code jstack <pid>} 或 {@code jcmd <pid> Thread.print}；JDK 9+ 也可用
 *         {@code jhsdb jstack}。排查 CPU 100% 时配合 {@code top -H -p <pid>} 找高消耗线程。</li>
 *     <li>程序内获取：{@link ThreadMXBean#dumpAllThreads(boolean, boolean)}，本类采用此方式。</li>
 * </ul>
 * <p>读转储先看线程状态（{@link Thread.State}）：
 * <ul>
 *     <li><b>BLOCKED</b>：卡在 synchronized 监视器锁入口，关注 "waiting to lock" 与 "locked by"。</li>
 *     <li><b>WAITING / TIMED_WAITING</b>：主动 park/wait/sleep，关注 "parking to wait for" 与调用栈。</li>
 *     <li><b>RUNNABLE</b>：正在执行或等待 CPU；大量 RUNNABLE 且停在业务代码可能是 CPU 瓶颈。</li>
 * </ul>
 * <p>本类构造 5 个处于不同状态的线程（持锁等待、锁竞争、park、sleep、自旋），打印其线程转储字段，
 * 最后逐一释放/中断并 join，保证程序优雅退出、不泄漏线程。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ThreadDumpDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "线程转储（Thread Dump）分析";
    private static final String SUBTITLE_CREATE = "1) 构造 5 种典型线程状态";
    private static final String SUBTITLE_DUMP = "2) 通过 ThreadMXBean 打印线程转储";
    private static final String LABEL_HOLDER = "持锁并等待（WAITING）";
    private static final String LABEL_CONTENDER = "锁竞争（BLOCKED）";
    private static final String LABEL_WAITER = "主动 park（WAITING）";
    private static final String LABEL_TIMED_WAITER = "限时 sleep（TIMED_WAITING）";
    private static final String LABEL_RUNNABLE = "自旋执行（RUNNABLE）";
    private static final String DUMP_THREAD_PREFIX = "dump-";
    private static final String HOLDER_NAME = "dump-holder";
    private static final String CONTENDER_NAME = "dump-contender";
    private static final String WAITER_NAME = "dump-waiter";
    private static final String TIMED_WAITER_NAME = "dump-timed-waiter";
    private static final String RUNNABLE_NAME = "dump-runnable";
    private static final String LABEL_TOTAL_THREADS = "JVM 当前线程总数";
    private static final String LABEL_LOCK_NAME = "等待的锁";
    private static final String LABEL_LOCK_OWNER = "持锁线程";
    private static final String LABEL_WAITED_TIME = "等待时长(ms)";
    private static final String LABEL_BLOCKED_TIME = "阻塞时长(ms)";
    private static final String LABEL_LOCKED_MONITORS = "持有监视器数";
    private static final String LABEL_TOP_FRAME = "栈顶帧";
    private static final String NO_OWNER = "<无>";
    private static final String FORMAT_TITLE = "%n%s%n%s%n%s%n";
    private static final String FORMAT_SUBTITLE = "%n%s%n";
    private static final String FORMAT_CREATE = "%s：%s%n";
    private static final String FORMAT_TOTAL = "%s：%d%n";
    private static final String FORMAT_THREAD_LINE = "%s | id=%d | state=%s%n";
    private static final String FORMAT_STRING_LONG = "  %s：%d%n";
    private static final String FORMAT_STRING_STRING = "  %s：%s%n";

    private static final long OBSERVE_MILLIS = 100L;
    private static final long TIMED_SLEEP_MILLIS = 60_000L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;
    private static final Object LOCK = new Object();

    private ThreadDumpDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf(FORMAT_TITLE, SEPARATOR, TITLE, SEPARATOR);

        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        // 争用监控默认关闭，开启后 getWaitedTime/getBlockedTime 才会累计真实时长
        if (bean.isThreadContentionMonitoringSupported()) {
            bean.setThreadContentionMonitoringEnabled(true);
        }

        CountDownLatch holderAcquired = new CountDownLatch(1);
        CountDownLatch releaseHolder = new CountDownLatch(1);
        AtomicBoolean spinFlag = new AtomicBoolean(true);

        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_CREATE);
        System.out.printf(FORMAT_CREATE, LABEL_HOLDER, HOLDER_NAME);
        System.out.printf(FORMAT_CREATE, LABEL_CONTENDER, CONTENDER_NAME);
        System.out.printf(FORMAT_CREATE, LABEL_WAITER, WAITER_NAME);
        System.out.printf(FORMAT_CREATE, LABEL_TIMED_WAITER, TIMED_WAITER_NAME);
        System.out.printf(FORMAT_CREATE, LABEL_RUNNABLE, RUNNABLE_NAME);

        Thread holder = new Thread(() -> holdLockAndWait(holderAcquired, releaseHolder), HOLDER_NAME);
        Thread contender = new Thread(() -> contendLock(holderAcquired), CONTENDER_NAME);
        Thread waiter = new Thread(ThreadDumpDemo::parkForever, WAITER_NAME);
        Thread timedWaiter = new Thread(ThreadDumpDemo::sleepLong, TIMED_WAITER_NAME);
        Thread runnable = new Thread(() -> spinWhile(spinFlag), RUNNABLE_NAME);

        holder.start();
        contender.start();
        waiter.start();
        timedWaiter.start();
        runnable.start();

        // 等 holder 真正持有锁，再等一小会让 contender 进入 BLOCKED、其余线程进入目标状态
        holderAcquired.await();
        Thread.sleep(OBSERVE_MILLIS);

        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_DUMP);
        dumpThreadStates(bean);

        // 逐一解除阻塞：释放锁、唤醒 park、中断 sleep、停止自旋
        releaseHolder.countDown();
        LockSupport.unpark(waiter);
        timedWaiter.interrupt();
        spinFlag.set(false);

        joinQuietly(holder);
        joinQuietly(contender);
        joinQuietly(waiter);
        joinQuietly(timedWaiter);
        joinQuietly(runnable);
    }

    /** 持锁后在 latch 上等待：线程状态为 WAITING，且仍持有 LOCK。 */
    private static void holdLockAndWait(CountDownLatch acquired, CountDownLatch release) {
        synchronized (LOCK) {
            acquired.countDown();
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** 等 holder 拿到锁后再竞争同一把锁，进入 BLOCKED。 */
    private static void contendLock(CountDownLatch holderAcquired) {
        try {
            holderAcquired.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        synchronized (LOCK) {
            // 拿到锁后立即结束
        }
    }

    /** LockSupport.park()：进入 WAITING，可被 unpark 唤醒。 */
    private static void parkForever() {
        LockSupport.park();
    }

    /** 长时间 sleep：进入 TIMED_WAITING，可被 interrupt 唤醒。 */
    private static void sleepLong() {
        try {
            Thread.sleep(TIMED_SLEEP_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 自旋：保持 RUNNABLE，由外部标志位停止。 */
    private static void spinWhile(AtomicBoolean spinFlag) {
        while (spinFlag.get()) {
            Thread.onSpinWait();
        }
    }

    /** 打印所有线程数，并详细打印本类构造的 5 个演示线程的转储字段。 */
    private static void dumpThreadStates(ThreadMXBean bean) {
        ThreadInfo[] infos = bean.dumpAllThreads(true, true);
        System.out.printf(FORMAT_TOTAL, LABEL_TOTAL_THREADS, infos.length);
        for (ThreadInfo info : infos) {
            if (!info.getThreadName().startsWith(DUMP_THREAD_PREFIX)) {
                continue;
            }
            System.out.printf(FORMAT_THREAD_LINE, info.getThreadName(), info.getThreadId(), info.getThreadState());
            System.out.printf(FORMAT_STRING_STRING, LABEL_LOCK_NAME, info.getLockName());
            System.out.printf(FORMAT_STRING_STRING, LABEL_LOCK_OWNER,
                    info.getLockOwnerName() == null ? NO_OWNER : info.getLockOwnerName());
            System.out.printf(FORMAT_STRING_LONG, LABEL_WAITED_TIME, info.getWaitedTime());
            System.out.printf(FORMAT_STRING_LONG, LABEL_BLOCKED_TIME, info.getBlockedTime());
            System.out.printf(FORMAT_STRING_LONG, LABEL_LOCKED_MONITORS, info.getLockedMonitors().length);
            StackTraceElement[] stack = info.getStackTrace();
            if (stack.length > 0) {
                System.out.printf(FORMAT_STRING_STRING, LABEL_TOP_FRAME, stack[0].toString());
            }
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
