package jasper.thread.jmm;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 【第三阶段 · JMM】指令重排序、as-if-serial 与 DCL 单例问题。
 *
 * <p><b>指令重排序</b>是编译器与处理器为了提升性能，在不改变<b>单线程</b>执行结果的前提下，对指令顺序做的调整。
 * 它遵循 <b>as-if-serial</b> 语义：存在数据依赖的操作不会被重排，无依赖的操作可能被重排。
 * 单线程下重排序不可感知，但在多线程下，缺乏同步的重排会破坏可见性与有序性。
 *
 * <p>典型案例是 <b>DCL（Double-Checked Locking）单例</b>：
 * {@code instance = new Singleton()} 实际包含「分配内存 → 初始化对象 → 把引用赋值给 instance」三步，
 * 第 2、3 步在无同步时可能被重排，导致其他线程拿到<b>非 null 但未初始化完成</b>的「半对象」。
 * 用 {@code volatile} 修饰实例引用即可禁止该重排（写屏障），这是 DCL 的正确写法。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ReorderDemo {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String TITLE = "指令重排序与 DCL 单例";
    private static final String SECTION_AS_IF_SERIAL = "【一】as-if-serial：单线程内有依赖的操作不会被重排，结果恒定";
    private static final String SECTION_REORDER = "【二】重排序现象：多线程下无依赖写被重排，可能出现 x=0 且 y=0";
    private static final String SECTION_DCL = "【三】DCL 单例：未加 volatile 的引用可能发布半初始化对象";
    private static final String LABEL_CONSISTENT = "as-if-serial 结果一致的次数";
    private static final String LABEL_ROUNDS = "实验轮数";
    private static final String LABEL_REORDER_OBSERVED = "观察到重排序（x==0 且 y==0）的次数";
    private static final String LABEL_UNSAFE_VALUE = "非 volatile DCL 读到的 value";
    private static final String LABEL_SAFE_VALUE = "volatile DCL 读到的 value";
    private static final String CONCLUSION_AS_IF_SERIAL = "结论：存在数据依赖的语句重排后不能改变单线程结果，故 c 恒为期望值。";
    private static final String CONCLUSION_REORDER = "结论：线程内 a=1 与 x=b 无依赖，可能被重排为 x=b 再 a=1，从而出现双 0。";
    private static final String CONCLUSION_DCL = "结论：安全 DCL 的引用必须加 volatile，禁止「分配-初始化-赋值」中的初始化与赋值重排。";
    private static final String NOTE = "说明：重排序实验为概率现象，观测次数受 JVM/硬件影响；DCL 结论与实现强相关。";
    private static final String FORMAT_STRING_INT = "%s：%d%n";
    private static final String FORMAT_LABEL = "%s%n";

    private static final String THREAD_ONE = "reorder-t1";
    private static final String THREAD_TWO = "reorder-t2";
    private static final String THREAD_DCL_READER = "dcl-reader";

    private static final int ORIGIN = 0;
    private static final int ONE = 1;
    private static final int A_VALUE = 1;
    private static final int B_VALUE = 1;
    private static final int AS_IF_SERIAL_EXPECTED = 2;
    private static final int AS_IF_SERIAL_ROUNDS = 100;
    private static final int REORDER_ROUNDS = 10_000;
    private static final int DCL_VALUE = 88;
    private static final int DCL_THREAD_COUNT = 8;
    private static final long TIMEOUT_SECONDS = 5L;
    private static final long MILLIS_PER_SECOND = 1_000L;

    /** 经典重排序实验共享变量。 */
    private static int x;
    private static int y;
    private static int a;
    private static int b;

    private ReorderDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printHeader();
        demoAsIfSerial();
        demoReorderPhenomenon();
        demoDcl();
    }

    /** as-if-serial：c 依赖 a、b，重排序不得改变其计算语义。 */
    private static void demoAsIfSerial() {
        System.out.println(SECTION_AS_IF_SERIAL);
        int consistent = ORIGIN;
        for (int i = ORIGIN; i < AS_IF_SERIAL_ROUNDS; i++) {
            int localA = A_VALUE;
            int localB = B_VALUE;
            int localC = localA + localB;
            if (localC == AS_IF_SERIAL_EXPECTED) {
                consistent++;
            }
        }
        System.out.printf(FORMAT_STRING_INT, LABEL_CONSISTENT, consistent);
        System.out.println(CONCLUSION_AS_IF_SERIAL);
    }

    /** 经典重排序实验：t1 写 a=1 后读 b，t2 写 b=1 后读 a；双 0 说明发生了 Store-Load 重排。 */
    private static void demoReorderPhenomenon() throws InterruptedException {
        System.out.println(SECTION_REORDER);
        int reorderObserved = ORIGIN;

        for (int round = ORIGIN; round < REORDER_ROUNDS; round++) {
            x = ORIGIN;
            y = ORIGIN;
            a = ORIGIN;
            b = ORIGIN;
            CountDownLatch start = new CountDownLatch(ONE);

            Thread t1 = new Thread(() -> {
                await(start);
                a = ONE;
                x = b;
            }, THREAD_ONE);

            Thread t2 = new Thread(() -> {
                await(start);
                b = ONE;
                y = a;
            }, THREAD_TWO);

            t1.start();
            t2.start();
            start.countDown();
            t1.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
            t2.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);

            if (x == ORIGIN && y == ORIGIN) {
                reorderObserved++;
            }
        }

        System.out.printf(FORMAT_STRING_INT, LABEL_ROUNDS, REORDER_ROUNDS);
        System.out.printf(FORMAT_STRING_INT, LABEL_REORDER_OBSERVED, reorderObserved);
        System.out.println(CONCLUSION_REORDER);
    }

    /** DCL 对照：非 volatile 引用理论上有半初始化风险；volatile 引用是正确写法。 */
    private static void demoDcl() throws InterruptedException {
        System.out.println(SECTION_DCL);

        int unsafeValue = UnsafeSingleton.getInstance(DCL_VALUE).getValue();
        System.out.printf(FORMAT_STRING_INT, LABEL_UNSAFE_VALUE, unsafeValue);

        Thread[] readers = new Thread[DCL_THREAD_COUNT];
        for (int i = ORIGIN; i < DCL_THREAD_COUNT; i++) {
            readers[i] = new Thread(() -> System.out.printf(FORMAT_STRING_INT,
                    LABEL_SAFE_VALUE, SafeSingleton.getInstance(DCL_VALUE).getValue()), THREAD_DCL_READER);
            readers[i].start();
        }
        for (Thread reader : readers) {
            reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        }
        System.out.println(CONCLUSION_DCL);
    }

    /** 等待门闩，取消启动异常时恢复中断标志。 */
    private static void await(CountDownLatch latch) {
        try {
            latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 打印标题栏。 */
    private static void printHeader() {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
        System.out.printf(FORMAT_LABEL, NOTE);
    }

    /** 错误示范：实例引用未加 volatile，初始化与赋值可能被重排，存在半初始化风险。 */
    private static final class UnsafeSingleton {

        private static UnsafeSingleton instance;
        private int value;

        private UnsafeSingleton(int value) {
            this.value = value;
        }

        private static UnsafeSingleton getInstance(int value) {
            if (instance == null) {
                synchronized (UnsafeSingleton.class) {
                    if (instance == null) {
                        // 三步：分配内存 -> 初始化 value -> 赋值 instance；第 2、3 步可能被重排
                        instance = new UnsafeSingleton(value);
                    }
                }
            }
            return instance;
        }

        private int getValue() {
            return value;
        }
    }

    /** 正确示范：实例引用用 volatile 修饰，写屏障禁止初始化与赋值重排，杜绝半对象发布。 */
    private static final class SafeSingleton {

        private static volatile SafeSingleton instance;
        private int value;

        private SafeSingleton(int value) {
            this.value = value;
        }

        private static SafeSingleton getInstance(int value) {
            if (instance == null) {
                synchronized (SafeSingleton.class) {
                    if (instance == null) {
                        instance = new SafeSingleton(value);
                    }
                }
            }
            return instance;
        }

        private int getValue() {
            return value;
        }
    }
}
