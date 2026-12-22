package jasper.thread.lock;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第四阶段 · 锁机制】乐观锁与悲观锁。
 *
 * <p><b>悲观锁</b>：假设并发冲突一定发生，先加锁再操作，独占资源直至释放。
 * 代表：synchronized、ReentrantLock、数据库 {@code SELECT ... FOR UPDATE}。
 * 写多读少、冲突频繁的场景更合适，但线程阻塞/唤醒有上下文切换开销。
 *
 * <p><b>乐观锁</b>：假设冲突很少发生，不加锁直接更新，通过 CAS + 失败重试保证正确性。
 * 代表：AtomicInteger、版本号机制（如数据库 version 字段）。
 * 读多写少、冲突少的场景吞吐更高，但冲突严重时重试开销大。
 *
 * <p>本例用同一并发任务分别实现两种计数器：synchronized（悲观）与 CAS 自旋（乐观），
 * 对比最终结果正确性与耗时，展示两种策略的取舍。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class OptimisticVsPessimisticDemo {

    private static final int THREAD_COUNT = 4;
    private static final int INCREMENT_PER_THREAD = 50_000;
    private static final int ONE = 1;
    private static final String LABEL_PESSIMISTIC = "悲观锁(synchronized)";
    private static final String LABEL_OPTIMISTIC = "乐观锁(CAS 重试)";
    private static final String THREAD_NAME_PREFIX = "counter-worker-";
    private static final String FORMAT_RESULT = "%s：结果=%d，耗时=%d ms%n";

    private OptimisticVsPessimisticDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        runPessimistic();
        runOptimistic();
    }

    /** 悲观锁：synchronized 独占，线程竞争失败会阻塞。 */
    private static void runPessimistic() throws InterruptedException {
        PessimisticCounter counter = new PessimisticCounter();
        long start = System.nanoTime();
        Thread[] threads = createThreads(counter::increment);
        joinAll(threads);
        System.out.printf(FORMAT_RESULT, LABEL_PESSIMISTIC, counter.getValue(), elapsedMillis(start));
    }

    /** 乐观锁：CAS 失败后自旋重试，不阻塞线程。 */
    private static void runOptimistic() throws InterruptedException {
        OptimisticCounter counter = new OptimisticCounter();
        long start = System.nanoTime();
        Thread[] threads = createThreads(counter::increment);
        joinAll(threads);
        System.out.printf(FORMAT_RESULT, LABEL_OPTIMISTIC, counter.getValue(), elapsedMillis(start));
    }

    private static Thread[] createThreads(Runnable task) {
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(task, THREAD_NAME_PREFIX + i);
            threads[i].start();
        }
        return threads;
    }

    private static long elapsedMillis(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }

    private static void joinAll(Thread[] threads) throws InterruptedException {
        for (Thread thread : threads) {
            thread.join();
        }
    }

    /** 悲观锁计数器：用 synchronized 保证 increment 的互斥与原子性。 */
    private static final class PessimisticCounter {
        private int value;

        private synchronized void increment() {
            value++;
        }

        private int getValue() {
            return value;
        }
    }

    /** 乐观锁计数器：CAS 成功才退出，失败则重试。 */
    private static final class OptimisticCounter {
        private final AtomicInteger value = new AtomicInteger();

        private void increment() {
            while (true) {
                int current = value.get();
                if (value.compareAndSet(current, current + ONE)) {
                    return;
                }
            }
        }

        private int getValue() {
            return value.get();
        }
    }
}
