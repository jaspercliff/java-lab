package jasper.thread.safety;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * 【第二阶段 · 线程安全问题】ThreadLocal 原理及应用。
 *
 * <p><b>核心原理</b>：每个 {@link Thread} 对象内部都有一个 {@code threadLocals} 字段，
 * 类型是 {@code ThreadLocalMap}。Map 的 key 是 ThreadLocal 实例（弱引用），value 是为
 * 当前线程保存的独立副本（强引用）。同一个 ThreadLocal 在不同线程中通过各自的 Map
 * 映射到不同 value，从而实现"同一份逻辑、每线程独立数据"。
 *
 * <p><b>坑点</b>：
 * <ul>
 *     <li><b>脏数据</b>：线程池会复用线程，若上一个任务 set 后未 remove，下一个任务
 *         直接 get 会读到上一个任务遗留的值。</li>
 *     <li><b>内存泄漏</b>：ThreadLocalMap 的 key 是弱引用，ThreadLocal 实例被 GC 后
 *         key 变为 null，但 value 仍是强引用且被线程持有；线程池中的线程长期不销毁，
 *         value 便一直无法回收。正确做法是 try-finally 中调用 remove()。</li>
 * </ul>
 *
 * <p>本例依次演示 set/get/remove 基本用法、线程隔离、线程池脏数据，以及正确的清理范式。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ThreadLocalDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR_UNIT = "-";
    private static final String SEPARATOR = SEPARATOR_UNIT.repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "ThreadLocal 原理与应用演示";
    private static final String SUBTITLE_BASIC = "① 基本用法：set / get / remove";
    private static final String SUBTITLE_ISOLATION = "② 线程隔离：子线程读不到主线程的副本";
    private static final String SUBTITLE_DIRTY = "③ 线程池复用导致的脏数据";
    private static final String SUBTITLE_PRINCIPLE = "④ 底层原理与内存泄漏";

    private static final String VALUE_MAIN = "主线程值";
    private static final String VALUE_CHILD = "子线程值";
    private static final String VALUE_DIRTY = "脏数据";
    private static final String VALUE_CLEAN = "清理后的值";
    private static final String LABEL_MAIN_BEFORE_REMOVE = "主线程 remove 前";
    private static final String LABEL_MAIN_AFTER_REMOVE = "主线程 remove 后";
    private static final String LABEL_CHILD_BEFORE_SET = "子线程 set 前";
    private static final String LABEL_CHILD_AFTER_SET = "子线程 set 后";
    private static final String LABEL_MAIN_AFTER_CHILD = "主线程（子线程修改后）";
    private static final String LABEL_TASK_ONE = "任务1 set 后未 remove";
    private static final String LABEL_TASK_TWO = "任务2 未 set 直接 get";
    private static final String LABEL_TASK_THREE = "任务3 finally remove";
    private static final String LABEL_TASK_FOUR = "任务4 未 set 直接 get";
    private static final String CHILD_THREAD_NAME = "threadlocal-child";
    private static final String POOL_THREAD_NAME = "threadlocal-pool-worker";

    private static final String FORMAT_VALUE = "  %s：%s%n";
    private static final String NOTE_PRINCIPLE = "  原理：每个 Thread 持有 threadLocals（ThreadLocalMap），以 ThreadLocal 为 key 映射到本线程独占的 value";
    private static final String NOTE_LEAK = "  泄漏：key 弱引用、value 强引用，key 被 GC 后 value 仍被线程持有 → 用完必须在 finally 中 remove()";

    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();
    private static final ThreadFactory POOL_THREAD_FACTORY = runnable -> {
        Thread thread = new Thread(runnable, POOL_THREAD_NAME);
        thread.setDaemon(true);
        return thread;
    };

    private ThreadLocalDemo() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demonstrateBasic();
        demonstrateIsolation();
        demonstrateDirtyData();

        System.out.println(SUBTITLE_PRINCIPLE);
        System.out.println(NOTE_PRINCIPLE);
        System.out.println(NOTE_LEAK);
    }

    /** 基本用法：set 写入副本，get 读取副本，remove 清除副本。 */
    private static void demonstrateBasic() {
        System.out.println(SUBTITLE_BASIC);

        CONTEXT.set(VALUE_MAIN);
        print(LABEL_MAIN_BEFORE_REMOVE, CONTEXT.get());
        CONTEXT.remove();
        print(LABEL_MAIN_AFTER_REMOVE, CONTEXT.get());
    }

    /** 线程隔离：子线程有 independent 副本，修改不会影响主线程。 */
    private static void demonstrateIsolation() throws InterruptedException {
        System.out.println(SUBTITLE_ISOLATION);

        CONTEXT.set(VALUE_MAIN);
        Thread child = new Thread(() -> {
            print(LABEL_CHILD_BEFORE_SET, CONTEXT.get());
            CONTEXT.set(VALUE_CHILD);
            print(LABEL_CHILD_AFTER_SET, CONTEXT.get());
            CONTEXT.remove();
        }, CHILD_THREAD_NAME);
        child.start();
        child.join();

        print(LABEL_MAIN_AFTER_CHILD, CONTEXT.get());
        CONTEXT.remove();
    }

    /**
     * 线程池复用：单线程池保证四个任务在同一线程执行。
     * 任务1 遗留的值被任务2 读到（脏数据）；任务3 用 try-finally 清理后，任务4 读到初始值。
     */
    private static void demonstrateDirtyData() throws Exception {
        System.out.println(SUBTITLE_DIRTY);

        ExecutorService pool = Executors.newSingleThreadExecutor(POOL_THREAD_FACTORY);
        try {
            pool.submit(() -> {
                CONTEXT.set(VALUE_DIRTY);
                print(LABEL_TASK_ONE, CONTEXT.get());
            }).get();

            pool.submit(() -> print(LABEL_TASK_TWO, CONTEXT.get())).get();

            pool.submit(() -> {
                try {
                    CONTEXT.set(VALUE_CLEAN);
                    print(LABEL_TASK_THREE, CONTEXT.get());
                } finally {
                    CONTEXT.remove();
                }
            }).get();

            pool.submit(() -> print(LABEL_TASK_FOUR, CONTEXT.get())).get();
        } finally {
            pool.shutdown();
        }
    }

    private static void print(String label, String value) {
        System.out.printf(FORMAT_VALUE, label, String.valueOf(value));
    }
}
