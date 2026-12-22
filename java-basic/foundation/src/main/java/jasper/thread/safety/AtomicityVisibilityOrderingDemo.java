package jasper.thread.safety;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第二阶段 · 线程安全问题】原子性、可见性、有序性。
 *
 * <p>Java 内存模型（JMM）围绕三大特性定义线程安全：
 * <ul>
 *     <li><b>原子性（Atomicity）</b>：一个操作不可分割，要么全部执行，要么都不执行。
 *         i++ 实际是"读-改-写"三步，非原子；AtomicInteger 或 synchronized 可保证原子性。</li>
 *     <li><b>可见性（Visibility）</b>：一个线程修改共享变量后，其他线程能立即看到。
 *         普通变量可能滞留在线程工作内存/寄存器中；volatile 保证修改立即刷新主内存并使其他线程缓存失效。</li>
 *     <li><b>有序性（Ordering）</b>：程序执行顺序按代码书写顺序进行。
 *         编译器/CPU 为优化可能重排序指令；volatile 通过内存屏障禁止特定重排序。</li>
 * </ul>
 *
 * <p>本例依次演示：普通 int 与 AtomicInteger 的累加差异；volatile 标志与普通标志
 * 在可见性上的差异；以及用 volatile 修饰的 DCL 单例如何避免重排序导致的"对象逸出"。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class AtomicityVisibilityOrderingDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR_UNIT = "-";
    private static final String SEPARATOR = SEPARATOR_UNIT.repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "原子性 · 可见性 · 有序性演示";
    private static final String SUBTITLE_ATOMICITY = "① 原子性（Atomicity）";
    private static final String SUBTITLE_VISIBILITY = "② 可见性（Visibility）";
    private static final String SUBTITLE_ORDERING = "③ 有序性（Ordering）";
    private static final String NOTE_ATOMICITY = "  说明：i++ 是读-改-写三步，非原子；详细对比见 safety/IncrementRaceDemo.java";
    private static final String NOTE_VISIBILITY = "  说明：普通标志结果依赖 JVM/硬件，可能观察不到；volatile 保证可见性";
    private static final String NOTE_ORDERING = "  说明：instance 必须 volatile，否则 new 的重排序可能让其他线程拿到半初始化对象";

    private static final int PARALLEL_THREAD_COUNT = 4;
    private static final int INCREMENTS_PER_THREAD = 100_000;
    private static final int EXPECTED_INCREMENT = PARALLEL_THREAD_COUNT * INCREMENTS_PER_THREAD;
    private static final String WORKER_NAME_PREFIX = "demo-worker-";
    private static final String OBSERVER_THREAD_NAME = "visibility-observer";
    private static final int SPIN_LIMIT = 50_000_000;
    private static final int SIGNAL_LATCH_COUNT = 1;
    private static final long OBSERVE_DELAY_MILLIS = 100L;

    private static final String LABEL_PLAIN_COUNTER = "普通 int";
    private static final String LABEL_ATOMIC_COUNTER = "AtomicInteger";
    private static final String LABEL_VOLATILE_FLAG = "volatile 标志";
    private static final String LABEL_PLAIN_FLAG = "普通标志";
    private static final String RESULT_SEEN = "及时观察到";
    private static final String RESULT_NOT_SEEN = "未观察到（可见性问题）";
    private static final String RESULT_SAME = "是";
    private static final String RESULT_DIFFERENT = "否";

    private static final String FORMAT_ATOMICITY = "  %s 累加=%d，%s 累加=%d，期望=%d%n";
    private static final String FORMAT_VISIBILITY = "  %s：观察者%s变化%n";
    private static final String FORMAT_ORDERING = "  DCL 单例：%d 个线程拿到同一实例=%s%n";

    private AtomicityVisibilityOrderingDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateAtomicity();
        demonstrateVisibility(true);
        demonstrateVisibility(false);
        demonstrateOrdering();
    }

    /** 原子性：对比普通 int 与 AtomicInteger 的并发累加结果。 */
    private static void demonstrateAtomicity() throws InterruptedException {
        System.out.println(SUBTITLE_ATOMICITY);

        MutableCounter plainCounter = new MutableCounter();
        AtomicInteger atomicCounter = new AtomicInteger();

        Runnable plainTask = () -> {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                plainCounter.increase();
            }
        };
        Runnable atomicTask = () -> {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                atomicCounter.incrementAndGet();
            }
        };

        runInParallel(plainTask);
        runInParallel(atomicTask);

        System.out.printf(FORMAT_ATOMICITY, LABEL_PLAIN_COUNTER, plainCounter.get(),
                LABEL_ATOMIC_COUNTER, atomicCounter.get(), EXPECTED_INCREMENT);
        System.out.println(NOTE_ATOMICITY);
    }

    /**
     * 可见性：观察者线程空转等待标志变化。
     *
     * @param useVolatile true 使用 volatile 标志，false 使用普通标志
     */
    private static void demonstrateVisibility(boolean useVolatile) throws InterruptedException {
        System.out.println(SUBTITLE_VISIBILITY);

        Flags flags = new Flags();
        CountDownLatch inLoop = new CountDownLatch(SIGNAL_LATCH_COUNT);
        boolean[] observed = {false};

        Thread observer = new Thread(() -> {
            inLoop.countDown();
            for (int i = 0; i < SPIN_LIMIT; i++) {
                if (readFlag(flags, useVolatile)) {
                    observed[0] = true;
                    break;
                }
            }
        }, OBSERVER_THREAD_NAME);

        observer.start();
        inLoop.await();
        // 等待观察者进入循环并被 JIT 编译，再改写标志，放大可见性差异
        Thread.sleep(OBSERVE_DELAY_MILLIS);
        writeFlag(flags, useVolatile);
        observer.join();

        String label = useVolatile ? LABEL_VOLATILE_FLAG : LABEL_PLAIN_FLAG;
        String result = observed[0] ? RESULT_SEEN : RESULT_NOT_SEEN;
        System.out.printf(FORMAT_VISIBILITY, label, result);
        System.out.println(NOTE_VISIBILITY);
    }

    /** 有序性：多个线程获取 DCL 单例，验证 volatile 保证下拿到的都是同一实例。 */
    private static void demonstrateOrdering() throws InterruptedException {
        System.out.println(SUBTITLE_ORDERING);

        LazySingleton[] instances = new LazySingleton[PARALLEL_THREAD_COUNT];
        AtomicInteger indexAllocator = new AtomicInteger();
        Runnable task = () -> {
            int index = indexAllocator.getAndIncrement();
            instances[index] = LazySingleton.getInstance();
        };

        runInParallel(task);

        boolean same = true;
        for (int i = 1; i < instances.length; i++) {
            if (instances[i] != instances[0]) {
                same = false;
                break;
            }
        }
        String result = same ? RESULT_SAME : RESULT_DIFFERENT;
        System.out.printf(FORMAT_ORDERING, PARALLEL_THREAD_COUNT, result);
        System.out.println(NOTE_ORDERING);
    }

    /** 启动 PARALLEL_THREAD_COUNT 个线程执行同一任务，并等待全部结束。 */
    private static void runInParallel(Runnable task) throws InterruptedException {
        CountDownLatch doneGate = new CountDownLatch(PARALLEL_THREAD_COUNT);
        for (int i = 0; i < PARALLEL_THREAD_COUNT; i++) {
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

    private static boolean readFlag(Flags flags, boolean useVolatile) {
        return useVolatile ? flags.volatileFlag : flags.plainFlag;
    }

    private static void writeFlag(Flags flags, boolean useVolatile) {
        if (useVolatile) {
            flags.volatileFlag = true;
        } else {
            flags.plainFlag = true;
        }
    }

    /** 可变计数器：value++ 非原子。 */
    private static final class MutableCounter {

        private int value;

        private void increase() {
            value++;
        }

        private int get() {
            return value;
        }
    }

    /** 两种标志位：volatile 修饰与非 volatile 修饰，用于可见性对比。 */
    private static final class Flags {

        private volatile boolean volatileFlag;
        private boolean plainFlag;
    }

    /** 双重检查锁定（DCL）单例：instance 必须 volatile 以禁止重排序。 */
    private static final class LazySingleton {

        private static volatile LazySingleton instance;

        private LazySingleton() {
        }

        private static LazySingleton getInstance() {
            if (instance == null) {
                synchronized (LazySingleton.class) {
                    if (instance == null) {
                        instance = new LazySingleton();
                    }
                }
            }
            return instance;
        }
    }
}
