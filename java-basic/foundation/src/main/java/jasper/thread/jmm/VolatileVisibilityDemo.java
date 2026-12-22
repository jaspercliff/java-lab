package jasper.thread.jmm;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第三阶段 · JMM】volatile 原理：可见性、禁止特定重排序、不保证复合操作原子性。
 *
 * <p><b>volatile 的两大语义</b>：
 * <ol>
 *     <li><b>可见性</b>：对 volatile 变量的写会立刻刷回主内存；读会使工作内存副本失效，重新从主内存加载。
 *         底层由写后插入的 StoreStore + StoreLoad 屏障、读后插入的 LoadLoad + LoadStore 屏障实现。</li>
 *     <li><b>有序性</b>：禁止把 volatile 写之前的普通写重排到写之后；禁止把 volatile 读之后的普通读写重排到读之前。</li>
 * </ol>
 * <p><b>注意</b>：volatile 只保证「单次读写」的可见性与有序性，<b>不保证复合操作（如 i++）的原子性</b>，
 * 因为 i++ 是「读-改-写」三步，volatile 无法把它们合并为一个原子动作。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class VolatileVisibilityDemo {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String TITLE = "volatile 原理与三大特性验证";
    private static final String SECTION_VISIBILITY = "【一】可见性：volatile stop 标志让工作线程稳定停止";
    private static final String SECTION_ORDERING = "【二】有序性：volatile 读写禁止特定指令重排序";
    private static final String SECTION_ATOMICITY = "【三】原子性：volatile 不保证 i++ 的复合操作原子性";
    private static final String LABEL_WORKER_SPINS = "工作线程自旋次数";
    private static final String LABEL_STOP_FLAG = "主线程置位后的 stop 值";
    private static final String LABEL_READER_SEES = "读线程看到的共享数据";
    private static final String LABEL_EXPECTED_TOTAL = "期望累加次数";
    private static final String LABEL_ACTUAL_TOTAL = "实际累加结果（volatile int）";
    private static final String LABEL_LOST_UPDATES = "丢失的更新次数";
    private static final String LABEL_ATOMIC_RESULT = "改用 AtomicInteger 后的结果";
    private static final String CONCLUSION_VISIBILITY = "结论：volatile 写刷回主内存，自旋线程第一时间观察到 stop=true 并退出。";
    private static final String CONCLUSION_ORDERING = "结论：volatile 读写形成的屏障禁止了重排序，读线程必然看到写线程先前的普通写。";
    private static final String CONCLUSION_ATOMICITY = "结论：volatile 只保证可见性，i++ 的读-改-写三步交错导致更新丢失，需 AtomicInteger/CAS 修复。";
    private static final String NOTE = "说明：三个演示相互独立，分别验证 volatile 的可见性、有序性与非原子性。";
    private static final String FORMAT_STRING_INT = "%s：%d%n";
    private static final String FORMAT_STRING_BOOLEAN = "%s：%b%n";
    private static final String FORMAT_LABEL = "%s%n";

    private static final String THREAD_WORKER = "volatile-worker";
    private static final String THREAD_WRITER = "volatile-writer";
    private static final String THREAD_READER = "volatile-reader";
    private static final String THREAD_INCREMENT_PREFIX = "volatile-increment-";

    private static final int ORIGIN = 0;
    private static final int ONE = 1;
    private static final int ORDER_DATA = 777;
    private static final int THREAD_COUNT = 8;
    private static final int INCREMENTS_PER_THREAD = 20_000;
    private static final long STOP_AFTER_MILLIS = 50L;
    private static final long TIMEOUT_SECONDS = 5L;
    private static final long MILLIS_PER_SECOND = 1_000L;

    /** volatile 停止标志：主线程置位后，工作线程必然观察到。 */
    private static volatile boolean stop;

    /** 普通共享数据，用于验证 volatile 建立的有序性。 */
    private static int sharedData;

    /** volatile 就绪标志：写线程数据就绪后置位。 */
    private static volatile boolean ready;

    /** volatile 计数器：演示复合操作非原子。 */
    private static volatile int volatileCounter;

    /** 原子计数器：修复方案。 */
    private static final AtomicInteger ATOMIC_COUNTER = new AtomicInteger();

    private VolatileVisibilityDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printHeader();
        demoVisibility();
        demoOrdering();
        demoAtomicity();
    }

    /** 可见性：工作线程自旋等待 volatile stop；主线程置位后工作线程稳定退出，不依赖不确定的时序。 */
    private static void demoVisibility() throws InterruptedException {
        System.out.println(SECTION_VISIBILITY);
        stop = false;
        CountDownLatch started = new CountDownLatch(ONE);

        Thread worker = new Thread(() -> {
            started.countDown();
            long spins = ORIGIN;
            while (!stop) {
                spins++;
                Thread.onSpinWait();
            }
            System.out.printf(FORMAT_STRING_INT, LABEL_WORKER_SPINS, spins);
        }, THREAD_WORKER);

        worker.start();
        started.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        Thread.sleep(STOP_AFTER_MILLIS);
        stop = true;
        worker.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);

        System.out.printf(FORMAT_STRING_BOOLEAN, LABEL_STOP_FLAG, stop);
        System.out.println(CONCLUSION_VISIBILITY);
    }

    /** 有序性：普通写 data 不能越过 volatile 写 ready；读线程读到 ready=true 后，data 必然已就绪。 */
    private static void demoOrdering() throws InterruptedException {
        System.out.println(SECTION_ORDERING);
        sharedData = ORIGIN;
        ready = false;

        Thread writer = new Thread(() -> {
            sharedData = ORDER_DATA;
            // volatile 写：写屏障禁止前面的普通写重排到其后
            ready = true;
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            // volatile 读：读屏障禁止后面的普通读重排到其前
            while (!ready) {
                Thread.onSpinWait();
            }
            System.out.printf(FORMAT_STRING_INT, LABEL_READER_SEES, sharedData);
        }, THREAD_READER);

        reader.start();
        writer.start();
        writer.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.println(CONCLUSION_ORDERING);
    }

    /** 原子性：多线程 volatile i++ 发生更新丢失；再用 AtomicInteger 演示正确写法。 */
    private static void demoAtomicity() throws InterruptedException {
        System.out.println(SECTION_ATOMICITY);
        int expectedTotal = THREAD_COUNT * INCREMENTS_PER_THREAD;

        volatileCounter = ORIGIN;
        runIncrementThreads(() -> {
            for (int i = ORIGIN; i < INCREMENTS_PER_THREAD; i++) {
                volatileCounter++;
            }
        });
        System.out.printf(FORMAT_STRING_INT, LABEL_EXPECTED_TOTAL, expectedTotal);
        System.out.printf(FORMAT_STRING_INT, LABEL_ACTUAL_TOTAL, volatileCounter);
        System.out.printf(FORMAT_STRING_INT, LABEL_LOST_UPDATES, expectedTotal - volatileCounter);

        ATOMIC_COUNTER.set(ORIGIN);
        runIncrementThreads(() -> {
            for (int i = ORIGIN; i < INCREMENTS_PER_THREAD; i++) {
                ATOMIC_COUNTER.incrementAndGet();
            }
        });
        System.out.printf(FORMAT_STRING_INT, LABEL_ATOMIC_RESULT, ATOMIC_COUNTER.get());
        System.out.println(CONCLUSION_ATOMICITY);
    }

    /** 启动 THREAD_COUNT 个线程执行同一任务，并等待全部结束。 */
    private static void runIncrementThreads(Runnable task) throws InterruptedException {
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = ORIGIN; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(task, THREAD_INCREMENT_PREFIX + i);
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        }
    }

    /** 打印标题栏。 */
    private static void printHeader() {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
        System.out.printf(FORMAT_LABEL, NOTE);
    }
}
