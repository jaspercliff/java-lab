package jasper.thread.lock;

/**
 * 【第四阶段 · 锁机制】synchronized 的三种使用方式与底层原理。
 *
 * <p><b>三种使用方式及其锁对象：</b>
 * <ul>
 *     <li>修饰实例方法：锁是当前实例对象 {@code this}。</li>
 *     <li>修饰静态方法：锁是当前类的 {@code Class} 对象（如 {@code SynchronizedUsageDemo.class}），全局唯一。</li>
 *     <li>修饰代码块：锁是 {@code synchronized(对象)} 括号中显式指定的任意对象，粒度更细。</li>
 * </ul>
 *
 * <p><b>底层原理：</b>synchronized 是 JVM 内置锁，由对象监视器 Monitor 实现。
 * 同步代码块经 {@code javap -c} 反编译可见 {@code monitorenter} / {@code monitorexit} 指令；
 * 同步方法没有这两条指令，而是通过方法访问标志 {@code ACC_SYNCHRONIZED} 隐式获取 Monitor。
 * 进入时执行 monitorenter（Monitor 计数 +1），退出时执行 monitorexit（计数 -1），计数归零才释放锁。
 *
 * <p>本例用三种方式分别保护计数器的自增，多线程累加结果与期望值一致，验证互斥性与原子性。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class SynchronizedUsageDemo {

    private static final String DASH = "-";
    private static final int SEPARATOR_LENGTH = 56;
    private static final String SEPARATOR = DASH.repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "synchronized 三种使用方式";
    private static final int THREAD_COUNT = 4;
    private static final int INCREMENT_PER_THREAD = 10_000;
    private static final String LABEL_INSTANCE = "实例方法锁(this)";
    private static final String LABEL_STATIC = "静态方法锁(Class)";
    private static final String LABEL_BLOCK = "代码块锁(指定对象)";
    private static final String THREAD_NAME_PREFIX = "sync-worker-";
    private static final String FORMAT_TITLE = "%s%n";
    private static final String FORMAT_RESULT = "%s：期望=%d，实际=%d%n";
    private static final Object BLOCK_LOCK = new Object();

    private int instanceCount;
    private static int staticCount;
    private int blockCount;

    private SynchronizedUsageDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf(FORMAT_TITLE, SEPARATOR);
        System.out.printf(FORMAT_TITLE, TITLE);
        System.out.printf(FORMAT_TITLE, SEPARATOR);

        SynchronizedUsageDemo demo = new SynchronizedUsageDemo();
        demo.runInstanceMethodLock();
        runStaticMethodLock();
        demo.runBlockLock();
    }

    /** 方式一：修饰实例方法，锁对象是 this。同一个 demo 实例的多个线程互斥。 */
    private void runInstanceMethodLock() throws InterruptedException {
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(this::instanceIncrementWithLock, THREAD_NAME_PREFIX + i);
            threads[i].start();
        }
        joinAll(threads);
        printResult(LABEL_INSTANCE, instanceCount);
    }

    /** 实例方法加锁：锁对象是 this，保护实例字段 instanceCount。 */
    private synchronized void instanceIncrementWithLock() {
        for (int i = 0; i < INCREMENT_PER_THREAD; i++) {
            instanceCount++;
        }
    }

    /** 方式二：修饰静态方法，锁对象是 SynchronizedUsageDemo.class，全局唯一。 */
    private static void runStaticMethodLock() throws InterruptedException {
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(SynchronizedUsageDemo::staticIncrementWithLock, THREAD_NAME_PREFIX + i);
            threads[i].start();
        }
        joinAll(threads);
        printResult(LABEL_STATIC, staticCount);
    }

    /** 静态方法加锁：锁对象是 Class 对象，保护静态字段 staticCount。 */
    private static synchronized void staticIncrementWithLock() {
        for (int i = 0; i < INCREMENT_PER_THREAD; i++) {
            staticCount++;
        }
    }

    /** 方式三：同步代码块，锁对象是显式指定的 BLOCK_LOCK，可缩小临界区范围。 */
    private void runBlockLock() throws InterruptedException {
        Thread[] threads = new Thread[THREAD_COUNT];
        for (int i = 0; i < THREAD_COUNT; i++) {
            threads[i] = new Thread(this::blockIncrementWithLock, THREAD_NAME_PREFIX + i);
            threads[i].start();
        }
        joinAll(threads);
        printResult(LABEL_BLOCK, blockCount);
    }

    /** 代码块加锁：只对必要逻辑加锁，锁对象是 BLOCK_LOCK。 */
    private void blockIncrementWithLock() {
        synchronized (BLOCK_LOCK) {
            for (int i = 0; i < INCREMENT_PER_THREAD; i++) {
                blockCount++;
            }
        }
    }

    private static void printResult(String label, int actual) {
        System.out.printf(FORMAT_RESULT, label, THREAD_COUNT * INCREMENT_PER_THREAD, actual);
    }

    private static void joinAll(Thread[] threads) throws InterruptedException {
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
