package jasper.thread.lock;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * 【第四阶段 · 锁机制】CAS 与 ABA 问题。
 *
 * <p><b>CAS（Compare And Swap）</b>：无锁原子操作，三个操作数——内存位置 V、预期值 A、新值 B。
 * 仅当 V 的值等于 A 时才把 V 改为 B，否则不做修改并重试。底层依赖 CPU 的 cmpxchg 指令保证原子性。
 * <p>CAS 的三大问题：① ABA 问题；② 自旋失败带来 CPU 开销；③ 只能保证一个共享变量的原子操作。
 *
 * <p><b>ABA 问题</b>：一个值从 A 改为 B 又改回 A，CAS 检查时仍认为是 A，从而"误判"为未被修改过。
 * 解决方式：使用 {@link AtomicStampedReference} 附加版本号（时间戳），值相同但版本号不同则 CAS 失败。
 *
 * <p>本例先演示 CAS 基本行为，再演示普通引用无法识别 A→B→A，最后用版本号成功识别 ABA。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class CasAbaDemo {

    private static final int INITIAL_VALUE = 0;
    private static final int UPDATED_VALUE = 1;
    private static final int STAMP_HOLDER_SIZE = 1;
    private static final String VALUE_A = "A";
    private static final String VALUE_B = "B";
    private static final String VALUE_C = "C";
    private static final int INITIAL_STAMP = 1;
    private static final int SECOND_STAMP = 2;
    private static final int THIRD_STAMP = 3;
    private static final String LABEL_CAS = "① CAS 基本行为";
    private static final String LABEL_ABA_REF = "② AtomicReference 的 ABA 问题";
    private static final String LABEL_ABA_STAMPED = "③ AtomicStampedReference 解决 ABA";
    private static final String FORMAT_SECTION = "%s%n";
    private static final String FORMAT_BOOL = "%s：%s%n";
    private static final String FORMAT_VALUE = "%s：当前值=%s%n";
    private static final String FORMAT_STAMP = "%s：当前值=%s，版本号=%d%n";
    private static final String MSG_CAS_MATCH = "首次 compareAndSet(0,1) 期望值匹配，更新成功";
    private static final String MSG_CAS_MISMATCH = "再次 compareAndSet(0,1) 期望值已不匹配，更新失败";
    private static final String MSG_ABA_REF = "值经历 A→B→A 后，CAS(A→C) 是否成功";
    private static final String MSG_ABA_REF_FINAL = "AtomicReference 最终值";
    private static final String MSG_ABA_STAMPED = "值经历 A→B→A（版本号 1→2→3）后，CAS(A→C,1→2) 是否成功";
    private static final String MSG_ABA_STAMPED_FINAL = "AtomicStampedReference 最终状态";

    private CasAbaDemo() {
    }

    public static void main(String[] args) {
        printSection(LABEL_CAS);
        demonstrateCas();

        printSection(LABEL_ABA_REF);
        demonstrateAbaWithAtomicReference();

        printSection(LABEL_ABA_STAMPED);
        demonstrateAbaWithStampedReference();
    }

    /** ① CAS 基本行为：期望值匹配才更新，不匹配则失败。 */
    private static void demonstrateCas() {
        AtomicInteger counter = new AtomicInteger(INITIAL_VALUE);
        boolean first = counter.compareAndSet(INITIAL_VALUE, UPDATED_VALUE);
        System.out.printf(FORMAT_BOOL, MSG_CAS_MATCH, first);

        boolean second = counter.compareAndSet(INITIAL_VALUE, UPDATED_VALUE);
        System.out.printf(FORMAT_BOOL, MSG_CAS_MISMATCH, second);
    }

    /** ② ABA 问题：AtomicReference 只比较值，无法感知 A→B→A 的中间变化。 */
    private static void demonstrateAbaWithAtomicReference() {
        AtomicReference<String> ref = new AtomicReference<>(VALUE_A);
        String observed = ref.get();

        // 模拟另一个线程：A → B → A
        ref.compareAndSet(VALUE_A, VALUE_B);
        ref.compareAndSet(VALUE_B, VALUE_A);

        // 当前线程认为值仍是 A，CAS 成功，但中间其实被改过
        boolean success = ref.compareAndSet(observed, VALUE_C);
        System.out.printf(FORMAT_BOOL, MSG_ABA_REF, success);
        System.out.printf(FORMAT_VALUE, MSG_ABA_REF_FINAL, ref.get());
    }

    /** ③ 用版本号识别 ABA：值和版本号都匹配才更新。 */
    private static void demonstrateAbaWithStampedReference() {
        AtomicStampedReference<String> ref = new AtomicStampedReference<>(VALUE_A, INITIAL_STAMP);
        int[] stampHolder = new int[STAMP_HOLDER_SIZE];
        String observed = ref.get(stampHolder);
        int observedStamp = stampHolder[0];

        // 模拟另一个线程：A(1) → B(2) → A(3)，值回到 A 但版本号已变
        ref.compareAndSet(VALUE_A, VALUE_B, observedStamp, SECOND_STAMP);
        ref.compareAndSet(VALUE_B, VALUE_A, SECOND_STAMP, THIRD_STAMP);

        // 期望版本号仍是 1，实际为 3，CAS 失败，成功识别 ABA
        boolean success = ref.compareAndSet(observed, VALUE_C, observedStamp, SECOND_STAMP);
        System.out.printf(FORMAT_BOOL, MSG_ABA_STAMPED, success);
        System.out.printf(FORMAT_STAMP, MSG_ABA_STAMPED_FINAL, ref.get(stampHolder), stampHolder[0]);
    }

    private static void printSection(String label) {
        System.out.printf(FORMAT_SECTION, label);
    }
}
