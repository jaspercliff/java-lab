package jasper.thread.safety;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第二阶段 · 线程安全问题】i++ 为什么不是线程安全。
 *
 * <p>i++ 看似一条语句，实际对应三条 JVM 指令："读取当前值 → 加 1 → 写回新值"（读-改-写）。
 * 这三步不是原子操作：线程 A 读取后、写回前，线程 B 可能也读取了同一个旧值，
 * 两者各自加 1 后写回，最终只增加了一次，这就是<b>丢失更新（lost update）</b>。
 *
 * <p>本例用 THREAD_COUNT 个线程各循环 LOOP_COUNT 次累加，期望值为两者之积，
 * 对比三种实现：
 * <ul>
 *     <li><b>无保护</b>：直接 value++，结果明显小于期望值，稳定复现丢失更新。</li>
 *     <li><b>synchronized</b>：将读-改-写包成临界区，互斥执行，结果正确。</li>
 *     <li><b>AtomicInteger</b>：CAS（Compare-And-Swap）实现原子自增，结果正确且无锁竞争。</li>
 * </ul>
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class IncrementRaceDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR_UNIT = "-";
    private static final String SEPARATOR = SEPARATOR_UNIT.repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "i++ 线程安全对比演示";
    private static final String LABEL_UNSAFE = "无保护（i++）";
    private static final String LABEL_SYNCHRONIZED = "synchronized";
    private static final String LABEL_ATOMIC = "AtomicInteger";
    private static final String RESULT_CORRECT = "正确";
    private static final String RESULT_LOST_UPDATE = "发生丢失更新";
    private static final String FORMAT_RESULT = "%s：结果=%d，期望=%d，结论=%s%n";

    private static final int THREAD_COUNT = 8;
    private static final int LOOP_COUNT = 500_000;
    private static final int EXPECTED_VALUE = THREAD_COUNT * LOOP_COUNT;
    private static final int START_GATE_COUNT = 1;
    private static final String WORKER_NAME_PREFIX = "increment-worker-";

    private IncrementRaceDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        runIncrement(new UnsafeCounter(), LABEL_UNSAFE);
        runIncrement(new SynchronizedCounter(), LABEL_SYNCHRONIZED);
        runIncrement(new AtomicCounter(), LABEL_ATOMIC);
    }

    /** 启动线程并发累加指定计数器，并打印结果与期望值的对比。 */
    private static void runIncrement(Counter counter, String label) throws InterruptedException {
        CountDownLatch startGate = new CountDownLatch(START_GATE_COUNT);
        CountDownLatch doneGate = new CountDownLatch(THREAD_COUNT);

        for (int i = 0; i < THREAD_COUNT; i++) {
            Thread worker = new Thread(() -> addInLoop(counter, startGate, doneGate),
                    WORKER_NAME_PREFIX + i);
            worker.start();
        }

        startGate.countDown();
        doneGate.await();

        int actual = counter.value();
        String result = actual == EXPECTED_VALUE ? RESULT_CORRECT : RESULT_LOST_UPDATE;
        System.out.printf(FORMAT_RESULT, label, actual, EXPECTED_VALUE, result);
    }

    /** 单个线程的任务：等待发令后循环累加，结束时通知 doneGate。 */
    private static void addInLoop(Counter counter, CountDownLatch startGate, CountDownLatch doneGate) {
        try {
            startGate.await();
            for (int i = 0; i < LOOP_COUNT; i++) {
                counter.increment();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            doneGate.countDown();
        }
    }

    /** 计数器抽象，便于对比三种实现。 */
    private interface Counter {

        void increment();

        int value();
    }

    /** 无保护版本：value++ 非原子，并发下丢失更新。 */
    private static final class UnsafeCounter implements Counter {

        private int value;

        @Override
        public void increment() {
            value++;
        }

        @Override
        public int value() {
            return value;
        }
    }

    /** synchronized 版本：将读-改-写包成临界区，保证原子性与可见性。 */
    private static final class SynchronizedCounter implements Counter {

        private int value;

        @Override
        public synchronized void increment() {
            value++;
        }

        @Override
        public synchronized int value() {
            return value;
        }
    }

    /** AtomicInteger 版本：基于 CAS 的自增，无锁且原子。 */
    private static final class AtomicCounter implements Counter {

        private final AtomicInteger value = new AtomicInteger();

        @Override
        public void increment() {
            value.incrementAndGet();
        }

        @Override
        public int value() {
            return value.get();
        }
    }
}
