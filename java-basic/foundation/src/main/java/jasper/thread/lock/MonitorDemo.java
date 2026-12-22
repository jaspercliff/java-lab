package jasper.thread.lock;

/**
 * 【第四阶段 · 锁机制】对象监视器 Monitor 与两种队列。
 *
 * <p>Monitor 是 synchronized 的底层实现，每个 Java 对象都关联一个 Monitor，核心结构：
 * <ul>
 *     <li><b>Owner</b>：当前持有锁的线程，同一时刻只有一个。</li>
 *     <li><b>EntryList（同步队列）</b>：竞争锁失败的线程进入此队列，锁释放后有机会成为新 Owner。</li>
 *     <li><b>WaitSet（等待队列）</b>：调用 wait() 的线程释放锁并进入此队列，等待被唤醒。</li>
 * </ul>
 *
 * <p><b>队列迁移：</b>Owner 调用 wait() → 释放锁并进入 WaitSet；EntryList 中的线程竞争成功成为新 Owner；
 * 新 Owner 调用 notify()/notifyAll() → WaitSet 中的线程被唤醒，重新回到 EntryList 竞争锁。
 *
 * <p>⚠️ 面试辨析：BLOCKED 表示线程在 EntryList 竞争监视器锁；WAITING 表示线程在 WaitSet 等待条件。
 * wait() 会释放锁，notify() 本身不会释放锁（需等临界区结束）。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class MonitorDemo {

    private static final Object LOCK = new Object();
    private static final long HOLD_MILLIS = 200L;
    private static final long CONTENDER_HOLD_MILLIS = 400L;
    private static final long OBSERVE_MILLIS = 100L;
    private static final String NAME_OWNER = "monitor-owner";
    private static final String NAME_CONTENDER = "monitor-contender";
    private static final String LABEL_ENTRY_LIST = "EntryList(同步队列)";
    private static final String LABEL_WAIT_SET = "WaitSet(等待队列)";
    private static final String FORMAT_STATE = "%-12s -> %-12s%n";
    private static final String FORMAT_EVENT = "%s%n";
    private static final String MSG_OWNER_ACQUIRED = "Owner 线程已持有锁，即将 wait() 释放锁并进入 WaitSet";
    private static final String MSG_CONTENDER_ACQUIRED = "EntryList 中的线程获得锁，成为新的 Owner";
    private static final String MSG_NOTIFY = "新 Owner 调用 notifyAll()，WaitSet 中的线程被唤醒转回 EntryList";
    private static final String MSG_OWNER_REACQUIRED = "原 Owner 重新获得锁，执行完毕";

    private MonitorDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        Thread owner = new Thread(MonitorDemo::ownerTask, NAME_OWNER);
        Thread contender = new Thread(MonitorDemo::contenderTask, NAME_CONTENDER);

        owner.start();
        Thread.sleep(OBSERVE_MILLIS);
        contender.start();
        Thread.sleep(OBSERVE_MILLIS);
        printState(LABEL_ENTRY_LIST, contender.getState());

        // 等待 Owner 的 sleep 结束并调用 wait()：Owner 进入 WaitSet，锁被释放
        Thread.sleep(HOLD_MILLIS);
        printState(LABEL_WAIT_SET, owner.getState());

        owner.join();
        contender.join();
    }

    /** Owner 任务：持锁 → wait() 进入 WaitSet → 被唤醒后重新获得锁。 */
    private static void ownerTask() {
        synchronized (LOCK) {
            System.out.printf(FORMAT_EVENT, MSG_OWNER_ACQUIRED);
            try {
                Thread.sleep(HOLD_MILLIS);
                LOCK.wait();
                System.out.printf(FORMAT_EVENT, MSG_OWNER_REACQUIRED);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** 竞争线程：在 EntryList 等待 → 获得锁成为新 Owner → notifyAll() 唤醒 WaitSet。 */
    private static void contenderTask() {
        synchronized (LOCK) {
            System.out.printf(FORMAT_EVENT, MSG_CONTENDER_ACQUIRED);
            try {
                Thread.sleep(CONTENDER_HOLD_MILLIS);
                System.out.printf(FORMAT_EVENT, MSG_NOTIFY);
                LOCK.notifyAll();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void printState(String queue, Thread.State state) {
        System.out.printf(FORMAT_STATE, queue, state);
    }
}
