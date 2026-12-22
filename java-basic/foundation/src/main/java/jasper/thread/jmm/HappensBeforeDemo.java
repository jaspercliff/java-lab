package jasper.thread.jmm;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 【第三阶段 · JMM】happens-before 先行发生原则。
 *
 * <p><b>happens-before（HB）</b>是 JMM 判断「数据是否存在竞争、线程是否安全」的根本依据：
 * 若操作 A happens-before 操作 B，则 A 产生的影响（修改的变量、发送的消息、调用的方法）对 B 可见，
 * 且 A 的执行顺序排在 B 之前。它是<b>可见性</b>与<b>有序性</b>的统一保证，
 * 底层由 volatile 规则、监视器锁规则等配合内存屏障实现。
 *
 * <p>本例逐一演示主流 HB 规则：程序次序、volatile、管程锁定、线程启动、线程终止（join）、传递性，
 * 前 6 条均通过确定性代码验证；「对象终结规则」因 finalize 已废弃，仅在注释中说明。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class HappensBeforeDemo {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String TITLE = "happens-before 先行发生原则";
    private static final String RULE_PROGRAM_ORDER = "① 程序次序规则：单线程内，前面的操作 happens-before 后面的操作";
    private static final String RULE_VOLATILE = "② volatile 变量规则：对 volatile 写 happens-before 后续对该变量的读";
    private static final String RULE_LOCK = "③ 管程锁定规则：unlock happens-before 后面对同一锁的 lock";
    private static final String RULE_START = "④ 线程启动规则：start() happens-before 子线程的每个动作";
    private static final String RULE_JOIN = "⑤ 线程终止规则：线程所有操作 happens-before 对它的终止检测（join 返回）";
    private static final String RULE_TRANSITIVITY = "⑥ 传递性：A hb B 且 B hb C，则 A hb C";
    private static final String LABEL_RESULT = "结果";
    private static final String LABEL_CHILD_SEES = "子线程看到的共享值";
    private static final String LABEL_READER_SEES = "读线程看到的共享值";
    private static final String LABEL_MAIN_SEES = "主线程 join 后看到的共享值";
    private static final String LABEL_FINALIZER = "⑦ 对象终结规则（finalize 已废弃，仅说明）：对象构造完成 hb 其 finalize() 开始";
    private static final String NOTE = "说明：每条规则的输出即验证结果，所有值均由 happens-before 保证可见。";
    private static final String FORMAT_STRING_INT = "%s：%d%n";
    private static final String FORMAT_LABEL = "%s%n";

    private static final String THREAD_WRITER = "hb-writer";
    private static final String THREAD_READER = "hb-reader";
    private static final String THREAD_CHILD = "hb-child";

    private static final int ORIGIN = 0;
    private static final int PROGRAM_A = 10;
    private static final int PROGRAM_DELTA = 5;
    private static final int PROGRAM_EXPECTED = 15;
    private static final int VOLATILE_DATA = 11;
    private static final int LOCK_DATA = 22;
    private static final int START_DATA = 33;
    private static final int JOIN_DATA = 44;
    private static final int TRANSITIVE_DATA = 55;
    private static final int ONE = 1;
    private static final long TIMEOUT_SECONDS = 5L;
    private static final long MILLIS_PER_SECOND = 1_000L;
    private static final int MAX_READ_ATTEMPTS = 1_000_000;

    /** 共享的普通变量，存放于主内存。 */
    private static int sharedData;

    /** volatile 标志，用于建立 volatile 规则与传递性。 */
    private static volatile boolean volatileFlag;

    /** 管程锁对象，用于建立监视器锁规则。 */
    private static final Object LOCK = new Object();

    private HappensBeforeDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printHeader();
        programOrderRule();
        volatileRule();
        monitorLockRule();
        threadStartRule();
        threadJoinRule();
        transitivityRule();
        System.out.println(LABEL_FINALIZER);
    }

    /** 规则①：单线程内按程序次序执行，后一个操作必然看到前一个操作的结果。 */
    private static void programOrderRule() {
        System.out.println(RULE_PROGRAM_ORDER);
        int a = PROGRAM_A;
        int b = a + PROGRAM_DELTA;
        // a 的赋值 hb b 的计算，因此 b 必然等于 PROGRAM_EXPECTED
        System.out.printf(FORMAT_STRING_INT, LABEL_RESULT, b == PROGRAM_EXPECTED ? b : -PROGRAM_EXPECTED);
    }

    /** 规则②：volatile 写 hb 后续 volatile 读；读线程随后读普通变量也必然看到写线程的结果。 */
    private static void volatileRule() throws InterruptedException {
        System.out.println(RULE_VOLATILE);
        sharedData = ORIGIN;
        volatileFlag = false;
        CountDownLatch latch = new CountDownLatch(ONE);

        Thread writer = new Thread(() -> {
            sharedData = VOLATILE_DATA;
            volatileFlag = true;
            latch.countDown();
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            while (!volatileFlag) {
                Thread.onSpinWait();
            }
            System.out.printf(FORMAT_STRING_INT, LABEL_READER_SEES, sharedData);
        }, THREAD_READER);

        reader.start();
        writer.start();
        latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
    }

    /** 规则③：同一把锁上，writer 的 unlock hb reader 后续的 lock，故 reader 必然看到被保护变量的新值。 */
    private static void monitorLockRule() throws InterruptedException {
        System.out.println(RULE_LOCK);
        sharedData = ORIGIN;

        Thread writer = new Thread(() -> {
            synchronized (LOCK) {
                sharedData = LOCK_DATA;
            }
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            int attempts = ORIGIN;
            while (attempts < MAX_READ_ATTEMPTS) {
                synchronized (LOCK) {
                    if (sharedData == LOCK_DATA) {
                        System.out.printf(FORMAT_STRING_INT, LABEL_READER_SEES, sharedData);
                        return;
                    }
                }
                attempts++;
                Thread.yield();
            }
        }, THREAD_READER);

        writer.start();
        reader.start();
        writer.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
    }

    /** 规则④：main 在 start() 之前对共享变量的写，对子线程的所有动作可见。 */
    private static void threadStartRule() throws InterruptedException {
        System.out.println(RULE_START);
        sharedData = START_DATA;

        Thread child = new Thread(() ->
                System.out.printf(FORMAT_STRING_INT, LABEL_CHILD_SEES, sharedData), THREAD_CHILD);
        child.start();
        child.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
    }

    /** 规则⑤：子线程内所有操作 hb 主线程 join() 的返回，故 join 后主线程必然看到子线程的写入。 */
    private static void threadJoinRule() throws InterruptedException {
        System.out.println(RULE_JOIN);
        sharedData = ORIGIN;

        Thread child = new Thread(() -> sharedData = JOIN_DATA, THREAD_CHILD);
        child.start();
        child.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.printf(FORMAT_STRING_INT, LABEL_MAIN_SEES, sharedData);
    }

    /** 规则⑥：普通写 hb volatile 写（程序次序）→ volatile 写 hb volatile 读（规则②）→ volatile 读 hb 普通读（程序次序），故普通写 hb 普通读。 */
    private static void transitivityRule() throws InterruptedException {
        System.out.println(RULE_TRANSITIVITY);
        sharedData = ORIGIN;
        volatileFlag = false;

        Thread writer = new Thread(() -> {
            sharedData = TRANSITIVE_DATA;
            volatileFlag = true;
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            while (!volatileFlag) {
                Thread.onSpinWait();
            }
            // 借助传递性，reader 必然看到 TRANSITIVE_DATA
            System.out.printf(FORMAT_STRING_INT, LABEL_READER_SEES, sharedData);
        }, THREAD_READER);

        reader.start();
        writer.start();
        writer.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
    }

    /** 打印标题栏。 */
    private static void printHeader() {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
        System.out.printf(FORMAT_LABEL, NOTE);
    }
}
