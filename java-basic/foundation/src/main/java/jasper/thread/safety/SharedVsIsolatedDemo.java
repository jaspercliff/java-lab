package jasper.thread.safety;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第二阶段 · 线程安全问题】共享变量与线程隔离。
 *
 * <p>判断一个变量是否线程安全，首先要看它是"共享"还是"隔离"：
 * <ul>
 *     <li><b>共享变量</b>：实例字段、静态字段存放在堆中，同一对象的所有线程共享同一份数据，
 *         并发修改必须同步（synchronized / volatile / 原子类）。</li>
 *     <li><b>线程隔离</b>：方法内的局部变量存放在各线程独立的虚拟机栈帧中，天然不共享；
 *         每个线程各自 new 的对象实例同样互不干扰。</li>
 *     <li><b>ThreadLocal</b>：为每个线程提供一份独立变量副本，是"以空间换线程安全"的显式隔离手段。</li>
 * </ul>
 *
 * <p>本例用同一个"累加"场景演示三种形态：共享计数器汇总所有线程的修改；每线程独立计数器
 * 互不影响；ThreadLocal 让同一逻辑在不同线程持有不同副本，主线程读不到子线程的副本。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class SharedVsIsolatedDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR_UNIT = "-";
    private static final String SEPARATOR = SEPARATOR_UNIT.repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "共享变量与线程隔离演示";
    private static final String SUBTITLE_SHARED = "① 共享：所有线程操作同一个对象";
    private static final String SUBTITLE_ISOLATED = "② 隔离：每个线程持有自己的对象";
    private static final String SUBTITLE_THREAD_LOCAL = "③ ThreadLocal：同一逻辑、每线程独立副本";

    private static final String FORMAT_SHARED = "  共享计数器总和=%d，期望=%d（数据被所有线程共享）%n";
    private static final String FORMAT_ISOLATED = "  线程 %d：独立计数器=%d，期望=%d%n";
    private static final String FORMAT_THREAD_LOCAL = "  线程 %d：ThreadLocal 副本=%d，期望=%d%n";
    private static final String FORMAT_MAIN_THREAD_LOCAL = "  主线程：ThreadLocal 值=%d（未受子线程影响）%n";

    private static final int THREAD_COUNT = 4;
    private static final int LOOPS_PER_THREAD = 10_000;
    private static final int EXPECTED_SHARED = THREAD_COUNT * LOOPS_PER_THREAD;
    private static final int INITIAL_VALUE = 0;
    private static final String WORKER_NAME_PREFIX = "isolate-worker-";
    private static final ThreadLocal<Integer> LOCAL_COUNTER = ThreadLocal.withInitial(() -> INITIAL_VALUE);

    private SharedVsIsolatedDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateShared();
        demonstrateIsolated();
        demonstrateThreadLocal();
    }

    /** 共享：一个计数器对象被所有线程累加，最终汇总所有线程的修改。 */
    private static void demonstrateShared() throws InterruptedException {
        System.out.println(SUBTITLE_SHARED);

        SharedCounter shared = new SharedCounter();
        runInParallel(() -> {
            for (int i = 0; i < LOOPS_PER_THREAD; i++) {
                shared.increase();
            }
        });
        System.out.printf(FORMAT_SHARED, shared.value(), EXPECTED_SHARED);
    }

    /** 隔离：每个线程操作自己 new 的对象，结果互不影响。 */
    private static void demonstrateIsolated() throws InterruptedException {
        System.out.println(SUBTITLE_ISOLATED);

        int[] results = new int[THREAD_COUNT];
        AtomicInteger indexAllocator = new AtomicInteger();
        runInParallel(() -> {
            LocalCounter local = new LocalCounter();
            for (int i = 0; i < LOOPS_PER_THREAD; i++) {
                local.increase();
            }
            results[indexAllocator.getAndIncrement()] = local.value();
        });
        for (int i = 0; i < results.length; i++) {
            System.out.printf(FORMAT_ISOLATED, i, results[i], LOOPS_PER_THREAD);
        }
    }

    /** ThreadLocal：同一份逻辑，每个线程读写自己的副本，主线程不受影响。 */
    private static void demonstrateThreadLocal() throws InterruptedException {
        System.out.println(SUBTITLE_THREAD_LOCAL);

        int[] results = new int[THREAD_COUNT];
        AtomicInteger indexAllocator = new AtomicInteger();
        runInParallel(() -> {
            int value = LOCAL_COUNTER.get();
            for (int i = 0; i < LOOPS_PER_THREAD; i++) {
                value++;
            }
            LOCAL_COUNTER.set(value);
            results[indexAllocator.getAndIncrement()] = LOCAL_COUNTER.get();
            LOCAL_COUNTER.remove();
        });
        for (int i = 0; i < results.length; i++) {
            System.out.printf(FORMAT_THREAD_LOCAL, i, results[i], LOOPS_PER_THREAD);
        }
        System.out.printf(FORMAT_MAIN_THREAD_LOCAL, LOCAL_COUNTER.get());
    }

    /** 启动 THREAD_COUNT 个线程执行同一任务，并等待全部结束。 */
    private static void runInParallel(Runnable task) throws InterruptedException {
        CountDownLatch doneGate = new CountDownLatch(THREAD_COUNT);
        for (int i = 0; i < THREAD_COUNT; i++) {
            Thread worker = new Thread(() -> {
                try {
                    task.run();
                } finally {
                    doneGate.countDown();
                }
            }, WORKER_NAME_PREFIX + i);
            worker.start();
        }
        doneGate.await();
    }

    /** 共享计数器：value 是实例字段，被所有线程共享；这里用 synchronized 保证结果正确。 */
    private static final class SharedCounter {

        private int value;

        private synchronized void increase() {
            value++;
        }

        private synchronized int value() {
            return value;
        }
    }

    /** 独立计数器：每个线程自己创建，彼此隔离，无需同步。 */
    private static final class LocalCounter {

        private int value;

        private void increase() {
            value++;
        }

        private int value() {
            return value;
        }
    }
}
