package jasper.thread.jmm;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 【第三阶段 · JMM】final 的内存语义：final 域重排序规则与安全发布。
 *
 * <p><b>final 域的重排序规则</b>：
 * <ol>
 *     <li>写 final 域：JMM 禁止把 final 域的写重排序到构造函数之外，保证构造完成时 final 域已正确赋值。</li>
 *     <li>读 final 域：在同一个线程中，读对象的引用与读该对象的 final 域之间不能重排；
 *         只要对象被正确构造（构造期间没有 this 逸出），其他线程即使通过无同步的方式拿到引用，
 *         也<b>必定</b>能看到 final 域的初始化值，而非默认值。</li>
 * </ol>
 * <p>相对的，普通域没有这一保证：在「发布引用后读者读取」的数据竞争下，普通域可能仍是默认值 0。
 * 因此 final 域天然支持<b>安全发布</b>，是不可变对象（Immutable Object）线程安全的基石。
 *
 * <p>⚠️ 前提：构造函数中<b>不能让 this 引用逸出</b>。若在构造未结束时就发布 this，
 * 其他线程可能看到一个 final 域尚未赋值的「半构造对象」。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class FinalSemanticsDemo {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String TITLE = "final 的内存语义与安全发布";
    private static final String SECTION_FINAL_VISIBLE = "【一】final 域可见性：即使无同步发布，final 域也必为初始化值";
    private static final String SECTION_THIS_ESCAPE = "【二】this 逸出：构造中提前发布 this，final 域可能读到默认值";
    private static final String LABEL_FINAL_FIELD = "读到的 final 域（期望为初始化值）";
    private static final String LABEL_ORDINARY_FIELD = "读到的普通域（可能为默认值）";
    private static final String LABEL_LEAKED_ID = "this 逸出时读到的 id（可能为默认值）";
    private static final String LABEL_SAFE_ID = "正确构造后发布的 id（必为初始化值）";
    private static final String CONCLUSION_FINAL = "结论：对象正确构造时，final 域的初始化值对其他线程可见，普通域则无此保证。";
    private static final String CONCLUSION_ESCAPE = "结论：构造函数中禁止 this 逸出；final 的可见性保证以「正确构造」为前提。";
    private static final String NOTE = "说明：final 保证「正确构造」对象的安全发布；this 逸出会破坏这一前提。";
    private static final String FORMAT_STRING_INT = "%s：%d%n";
    private static final String FORMAT_LABEL = "%s%n";

    private static final String THREAD_WRITER = "final-writer";
    private static final String THREAD_READER = "final-reader";

    private static final int ORIGIN = 0;
    private static final int ONE = 1;
    private static final int FINAL_VALUE = 100;
    private static final int ORDINARY_VALUE = 200;
    private static final int LEAK_ID = 300;
    private static final int SAFE_ID = 400;
    private static final long MAX_SPINS = 1_000_000L;
    private static final int DELAY_SPINS = 5_000;
    private static final long TIMEOUT_SECONDS = 5L;
    private static final long MILLIS_PER_SECOND = 1_000L;

    /** 普通引用发布 FinalHolder，不加 volatile/synchronized。 */
    private static FinalHolder holder;

    /** volatile 引用仅用于让读者稳定观察到「已发布」这一事实，聚焦 final 域本身。 */
    private static volatile EscapedThis leakedRef;
    private static volatile SafeThis safeRef;

    private FinalSemanticsDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printHeader();
        demoFinalFieldVisibility();
        demoThisEscape();
    }

    /** final 域可见性：writer 无同步发布对象，reader 读 final 域必为初始化值，普通域可能仍为默认值。 */
    private static void demoFinalFieldVisibility() throws InterruptedException {
        System.out.println(SECTION_FINAL_VISIBLE);
        holder = null;
        CountDownLatch latch = new CountDownLatch(ONE);

        Thread writer = new Thread(() -> {
            holder = new FinalHolder(FINAL_VALUE, ORDINARY_VALUE);
            latch.countDown();
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            FinalHolder observed = holder;
            long spins = ORIGIN;
            while (observed == null && spins < MAX_SPINS) {
                spins++;
                Thread.onSpinWait();
                observed = holder;
            }
            if (observed != null) {
                System.out.printf(FORMAT_STRING_INT, LABEL_FINAL_FIELD, observed.finalValue);
                System.out.printf(FORMAT_STRING_INT, LABEL_ORDINARY_FIELD, observed.ordinaryValue);
            }
        }, THREAD_READER);

        reader.start();
        writer.start();
        latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.println(CONCLUSION_FINAL);
    }

    /** this 逸出：错误示范在构造中提前发布 this；正确示范在构造完成后才发布。 */
    private static void demoThisEscape() throws InterruptedException {
        System.out.println(SECTION_THIS_ESCAPE);
        leakedRef = null;
        safeRef = null;
        CountDownLatch latch = new CountDownLatch(ONE);

        Thread writer = new Thread(() -> {
            new EscapedThis(LEAK_ID);       // 构造中泄露 this
            safeRef = new SafeThis(SAFE_ID); // 构造完成后发布
            latch.countDown();
        }, THREAD_WRITER);

        Thread reader = new Thread(() -> {
            while (leakedRef == null) {
                Thread.onSpinWait();
            }
            System.out.printf(FORMAT_STRING_INT, LABEL_LEAKED_ID, leakedRef.id);

            while (safeRef == null) {
                Thread.onSpinWait();
            }
            System.out.printf(FORMAT_STRING_INT, LABEL_SAFE_ID, safeRef.id);
        }, THREAD_READER);

        reader.start();
        writer.start();
        latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.println(CONCLUSION_ESCAPE);
    }

    /** 打印标题栏。 */
    private static void printHeader() {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
        System.out.printf(FORMAT_LABEL, NOTE);
    }

    /** final 域 + 普通域共存：final 域的初始化值对其他线程可见，普通域无此保证。 */
    private static final class FinalHolder {

        private final int finalValue;
        private int ordinaryValue;

        private FinalHolder(int finalValue, int ordinaryValue) {
            this.ordinaryValue = ordinaryValue;
            // JMM 禁止把 final 域的写重排序到构造函数之外
            this.finalValue = finalValue;
        }
    }

    /** 错误示范：构造函数尚未结束时就把 this 发布到静态引用，读者可能看到未初始化的 final 域。 */
    private static final class EscapedThis {

        private final int id;

        private EscapedThis(int id) {
            leakedRef = this; // 错误：this 在构造完成前逸出
            // 人为放大赋值前的时间窗口，使「读者看到默认值」的现象更易复现
            for (int i = ORIGIN; i < DELAY_SPINS; i++) {
                Thread.onSpinWait();
            }
            this.id = id;
        }
    }

    /** 正确示范：构造完成后才发布引用，final 域的值对读者可见。 */
    private static final class SafeThis {

        private final int id;

        private SafeThis(int id) {
            this.id = id;
        }
    }
}
