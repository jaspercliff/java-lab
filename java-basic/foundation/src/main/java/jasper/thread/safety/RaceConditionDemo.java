package jasper.thread.safety;

import java.util.concurrent.CountDownLatch;

/**
 * 【第二阶段 · 线程安全问题】竞态条件与临界区。
 *
 * <p><b>线程安全（正确性定义）</b>：多个线程交替访问同一共享资源时，程序的执行结果
 * 始终与"单线程串行执行"一致——结果正确、可预测，不因线程调度的时序变化而改变。
 *
 * <p><b>竞态条件（Race Condition）</b>：多个线程对共享数据执行"先检查、后动作（check-then-act）"时，
 * 检查结果与真正使用结果之间被其他线程插入了修改，导致检查结果失效。本例的取款逻辑
 * "先判断余额是否足够，再扣减"就是典型的 check-then-act。
 *
 * <p><b>临界区（Critical Section）</b>：访问共享资源、必须互斥执行的代码段。
 * 本例中 {@link #withdrawSafe(int)} 用 synchronized 包裹的取款逻辑即为临界区：
 * 同一时刻只允许一个线程进入，退出时释放监视器锁，从而保证原子性与可见性。
 *
 * <p>演示方式：N 个线程通过 startGate 同时起跑，从同一账户取款。无保护版本因竞态
 * 出现"超取"（余额为负）；synchronized 版本结果恒为 0。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class RaceConditionDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR_UNIT = "-";
    private static final String SEPARATOR = SEPARATOR_UNIT.repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "竞态条件与临界区演示";
    private static final String UNSAFE_LABEL = "无保护版本";
    private static final String SAFE_LABEL = "synchronized 版本";
    private static final String FORMAT_RESULT = "%s：最终余额=%d，期望余额=%d，结论=%s%n";
    private static final String RESULT_CORRECT = "正确（线程安全）";
    private static final String RESULT_WRONG = "错误（发生超取/竞态）";

    private static final int THREAD_COUNT = 8;
    private static final int WITHDRAWALS_PER_THREAD = 20_000;
    private static final int WITHDRAW_AMOUNT = 1;
    private static final int INITIAL_BALANCE = THREAD_COUNT * WITHDRAWALS_PER_THREAD * WITHDRAW_AMOUNT;
    private static final int EXPECTED_BALANCE = 0;
    private static final int START_GATE_COUNT = 1;
    private static final String WORKER_NAME_PREFIX = "withdraw-worker-";

    private RaceConditionDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        runRace(false);
        runRace(true);
    }

    /**
     * 启动 THREAD_COUNT 个线程并发取款，并打印最终余额。
     *
     * @param safe true 使用 synchronized 保护临界区，false 使用无保护的竞态版本
     */
    private static void runRace(boolean safe) throws InterruptedException {
        Account account = new Account(INITIAL_BALANCE);
        CountDownLatch startGate = new CountDownLatch(START_GATE_COUNT);
        CountDownLatch doneGate = new CountDownLatch(THREAD_COUNT);

        for (int i = 0; i < THREAD_COUNT; i++) {
            Thread worker = new Thread(() -> withdrawInLoop(account, safe, startGate, doneGate),
                    WORKER_NAME_PREFIX + i);
            worker.start();
        }

        // 放闸，让所有线程尽量同时进入临界区，放大竞态效果
        startGate.countDown();
        doneGate.await();

        String label = safe ? SAFE_LABEL : UNSAFE_LABEL;
        String result = account.getBalance() == EXPECTED_BALANCE ? RESULT_CORRECT : RESULT_WRONG;
        System.out.printf(FORMAT_RESULT, label, account.getBalance(), EXPECTED_BALANCE, result);
    }

    /** 单个工作线程的任务：等待发令后循环取款，结束时通知 doneGate。 */
    private static void withdrawInLoop(Account account, boolean safe,
                                       CountDownLatch startGate, CountDownLatch doneGate) {
        try {
            startGate.await();
            for (int i = 0; i < WITHDRAWALS_PER_THREAD; i++) {
                if (safe) {
                    account.withdrawSafe(WITHDRAW_AMOUNT);
                } else {
                    account.withdrawUnsafe(WITHDRAW_AMOUNT);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            doneGate.countDown();
        }
    }

    /** 简化账户：仅保留取款所需的余额字段。 */
    private static final class Account {

        private int balance;

        private Account(int initialBalance) {
            this.balance = initialBalance;
        }

        /**
         * 竞态版本：check-then-act 两步之间没有任何同步保护。
         * 多个线程可能同时看到"余额足够"，随后各自扣减，导致超取。
         */
        private void withdrawUnsafe(int amount) {
            if (balance >= amount) {
                balance -= amount;
            }
        }

        /**
         * 线程安全版本：synchronized 将 check-then-act 合并为不可分割的原子操作，
         * 临界区内同一时刻只有一个线程，退出时释放锁并刷新共享变量到主内存。
         */
        private synchronized void withdrawSafe(int amount) {
            if (balance >= amount) {
                balance -= amount;
            }
        }

        private int getBalance() {
            return balance;
        }
    }
}
