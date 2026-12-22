package jasper.thread.jmm;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 【第三阶段 · JMM】Java 内存模型抽象：主内存与工作内存。
 *
 * <p><b>JMM（Java Memory Model）</b>是一套<b>抽象规范</b>，并非真实的硬件结构。它定义了线程与主内存之间的交互规则：
 * 所有共享变量都存放在<b>主内存</b>（可近似理解为堆与方法区）；每个线程拥有私有的<b>工作内存</b>
 * （对寄存器、CPU 高速缓存的抽象），其中保存了该线程用到的共享变量的<b>副本</b>。
 *
 * <p>线程对变量的所有操作（read / load / use / assign / store / write）都必须在工作内存中进行，
 * 不能直接读写主内存；不同线程之间也无法直接访问对方的工作内存，变量传递必须经过主内存。
 * 因此，若工作内存中的副本不及时刷新回主内存、或不及时失效重新加载，就会出现<b>可见性问题</b>。
 *
 * <p>本例用 volatile 写（强制把工作内存中的修改 store + write 刷回主内存）与 volatile 读
 * （强制从主内存 read + load 重新加载到工作内存），演示一次线程间借助主内存完成的可靠数据交互；
 * 并用普通变量做对照，说明「没有同步原语时，JMM 不保证读线程能及时看到修改」。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class JmmMemoryDemo {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String TITLE = "JMM 主内存与工作内存交互";
    private static final String SECTION_VOLATILE = "【一】volatile 标志：经主内存可靠传递";
    private static final String SECTION_PLAIN = "【二】普通标志：无同步，不保证及时可见";
    private static final String LABEL_EXPECTED = "主内存中的期望值";
    private static final String LABEL_OBSERVED = "读线程观察到的值";
    private static final String LABEL_SPINS = "读线程自旋次数（上限）";
    private static final String CONCLUSION_VOLATILE = "结论：volatile 写刷回主内存、volatile 读重新加载，读线程必然看到最新值。";
    private static final String CONCLUSION_PLAIN = "结论：普通变量缺乏同步原语，JMM 不保证读线程及时看到修改（本例仅作现象对照）。";
    private static final String FORMAT_STRING_INT = "%s：%d%n";
    private static final String THREAD_WRITER = "jmm-writer";
    private static final String THREAD_READER = "jmm-reader";

    private static final int EXPECTED_VALUE = 2026;
    private static final int ZERO = 0;
    private static final long MAX_SPINS = 1_000_000L;
    private static final long TIMEOUT_SECONDS = 5L;
    private static final long MILLIS_PER_SECOND = 1_000L;

    /** 共享变量，存放于主内存；volatile 写会把它刷回主内存。 */
    private static int sharedValue;

    /** volatile 标志：写线程置位后，读线程必须重新从主内存加载。 */
    private static volatile boolean volatilePublished;

    /** 普通标志：写线程置位后，JMM 不保证读线程及时看到。 */
    private static boolean plainPublished;

    /** 普通变量对照用的共享值。 */
    private static int plainValue;

    private JmmMemoryDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printHeader();
        demoVolatileInteraction();
        demoPlainInteraction();
    }

    /**  volatile 版本：writer 写数据后置位 volatile 标志，reader 自旋等待标志后读数据，确定性可见。 */
    private static void demoVolatileInteraction() throws InterruptedException {
        System.out.println(SECTION_VOLATILE);
        CountDownLatch writerDone = new CountDownLatch(1);

        Thread writer = new Thread(() -> {
            sharedValue = EXPECTED_VALUE;
            // volatile 写：插入 StoreStore + StoreLoad 屏障，工作内存修改被强制刷回主内存
            volatilePublished = true;
            writerDone.countDown();
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            // volatile 读：插入 LoadLoad + LoadStore 屏障，工作内存副本失效，重新从主内存加载
            while (!volatilePublished) {
                Thread.onSpinWait();
            }
            int observed = sharedValue;
            System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED, observed);
        }, THREAD_READER);

        reader.start();
        writer.start();
        writerDone.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.printf(FORMAT_STRING_INT, LABEL_EXPECTED, EXPECTED_VALUE);
        System.out.println(CONCLUSION_VOLATILE);
    }

    /** 普通变量版本：有界自旋，仅作「缺乏同步时可能读到旧值」的现象对照，不做强断言。 */
    private static void demoPlainInteraction() throws InterruptedException {
        System.out.println(SECTION_PLAIN);
        CountDownLatch writerDone = new CountDownLatch(1);

        Thread writer = new Thread(() -> {
            plainValue = EXPECTED_VALUE;
            plainPublished = true;
            writerDone.countDown();
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            long spins = ZERO;
            while (!plainPublished && spins < MAX_SPINS) {
                spins++;
                Thread.onSpinWait();
            }
            System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED, plainValue);
            System.out.printf(FORMAT_STRING_INT, LABEL_SPINS, spins);
        }, THREAD_READER);

        reader.start();
        writer.start();
        writerDone.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.printf(FORMAT_STRING_INT, LABEL_EXPECTED, EXPECTED_VALUE);
        System.out.println(CONCLUSION_PLAIN);
    }

    /** 打印标题栏。 */
    private static void printHeader() {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
    }
}
