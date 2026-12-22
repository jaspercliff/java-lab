package jasper.thread.lock;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 【第四阶段 · 锁机制】公平锁与非公平锁。
 *
 * <p>ReentrantLock 的构造器可指定公平性：{@code new ReentrantLock(true)} 为公平锁，
 * {@code new ReentrantLock(false)}（默认）为非公平锁。
 * <ul>
 *     <li><b>公平锁</b>：按线程等待的先后顺序（FIFO）分配锁，先到先得，不会插队。</li>
 *     <li><b>非公平锁</b>：锁释放的瞬间，新来的线程可能与队列头部线程竞争，允许插队。</li>
 * </ul>
 *
 * <p><b>优缺点对比：</b>公平锁避免线程饥饿，但维护队列带来额外开销、吞吐量较低；
 * 非公平锁减少线程切换、吞吐量高，但可能造成线程饥饿。
 * ⚠️ 默认推荐非公平锁：除非业务对"先来后到"有强要求，否则公平性带来的性能损失不划算。
 *
 * <p>本例让线程按编号依次进入竞争，打印实际获取锁的顺序，直观展示两种策略的差异。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class FairLockDemo {

    private static final int THREAD_COUNT = 5;
    private static final long HOLD_MILLIS = 20L;
    private static final long START_GAP_MILLIS = 10L;
    private static final String NAME_SEPARATOR = "-";
    private static final String LABEL_FAIR = "公平锁 ReentrantLock(true)";
    private static final String LABEL_NON_FAIR = "非公平锁 ReentrantLock(false)";
    private static final String FORMAT_SECTION = "%s%n";
    private static final String FORMAT_ORDER = "%s 实际获取顺序：%s%n";

    private FairLockDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf(FORMAT_SECTION, LABEL_FAIR);
        acquireInOrder(new ReentrantLock(true), LABEL_FAIR);

        System.out.printf(FORMAT_SECTION, LABEL_NON_FAIR);
        acquireInOrder(new ReentrantLock(false), LABEL_NON_FAIR);
    }

    /** 让线程按 index 顺序启动并竞争同一把锁，记录实际获取顺序。 */
    private static void acquireInOrder(ReentrantLock lock, String label) throws InterruptedException {
        List<Integer> order = new ArrayList<>();
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                lock.lock();
                try {
                    order.add(index);
                    Thread.sleep(HOLD_MILLIS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    lock.unlock();
                }
            }, label + NAME_SEPARATOR + i);
            threads[i].start();
            // 保证线程按 index 顺序进入竞争，才能体现公平/非公平差异
            Thread.sleep(START_GAP_MILLIS);
        }
        joinAll(threads);
        System.out.printf(FORMAT_ORDER, label, order);
    }

    private static void joinAll(Thread[] threads) throws InterruptedException {
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
