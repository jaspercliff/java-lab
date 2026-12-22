package jasper.thread.advanced;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 【第八阶段 · 高级并发与 JVM】Java 21 虚拟线程（Virtual Threads，JEP 444）。
 *
 * <p>传统平台线程（Platform Thread）与 OS 内核线程 1:1 映射，创建昂贵、上下文切换涉及系统调用，
 * 在 IO 密集型高并发场景下很快耗尽线程数。虚拟线程由 JVM 调度，采用 <b>M:N</b> 模型：
 * 海量虚拟线程（M）挂载在少量平台线程（Carrier Thread，N）上运行。
 * <ul>
 *     <li><b>挂载（Mount）</b>：虚拟线程被分配到载体线程上执行。</li>
 *     <li><b>卸载（Unmount）</b>：遇到阻塞 IO / {@code Thread.sleep} 时，虚拟线程状态存入堆内存并让出载体线程，
 *         载体线程可立刻执行其他虚拟线程；IO 完成后再重新挂载。</li>
 * </ul>
 * <p>虚拟线程默认是<b>守护线程</b>，优先级固定为 {@code NORMAL}，且不能通过池化复用——
 * 正确用法是"一个任务一个虚拟线程"，用 {@link Executors#newVirtualThreadPerTaskExecutor()} 创建执行器，
 * 再用 try-with-resources 保证关闭（close 会等待所有任务完成）。
 * <p>⚠️ 注意：虚拟线程在 {@code synchronized} 块/方法内或执行本地方法时发生阻塞会"钉住（pin）"载体线程，
 * 此时无法卸载；高并发 IO 场景应优先用 {@code ReentrantLock} 替代 synchronized。
 * <p>本类先演示 {@code Thread.ofVirtual()} 的基本用法，再对比固定大小平台线程池与虚拟线程执行器
 * 在"模拟 IO 阻塞"场景下的耗时差异。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class VirtualThreadDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "Java 21 虚拟线程";
    private static final String SUBTITLE_BASIC = "1) Thread.ofVirtual() 基本用法";
    private static final String SUBTITLE_COMPARE = "2) IO 密集型：平台线程 vs 虚拟线程";
    private static final String VT_NAME_PREFIX = "vt-basic";
    private static final long VT_NAME_COUNTER_START = 0L;
    private static final String LABEL_THREAD_INFO = "虚拟线程任务";
    private static final String LABEL_PLATFORM = "平台线程池（固定大小）耗时";
    private static final String LABEL_VIRTUAL = "虚拟线程执行器耗时";
    private static final String LABEL_TASK_COUNT = "提交任务数";
    private static final String LABEL_IO_BLOCK = "单任务模拟 IO 阻塞";
    private static final String LABEL_SPEEDUP = "加速比（平台/虚拟）";
    private static final String FORMAT_TITLE = "%n%s%n%s%n%s%n";
    private static final String FORMAT_SUBTITLE = "%n%s%n";
    private static final String FORMAT_THREAD_INFO = "%s：name=%s，isVirtual=%b%n";
    private static final String FORMAT_MILLIS = "%s：%d ms%n";
    private static final String FORMAT_STRING_LONG = "%s：%d%n";
    private static final String FORMAT_SPEEDUP = "%s：%.2f x%n";

    private static final int TASK_COUNT = 100;
    private static final long IO_BLOCK_MILLIS = 100L;
    private static final int PLATFORM_POOL_SIZE = 10;

    private VirtualThreadDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.printf(FORMAT_TITLE, SEPARATOR, TITLE, SEPARATOR);
        basicVirtualThread();
        comparePlatformAndVirtual();
    }

    /** 用 Thread.ofVirtual() 创建并启动一个虚拟线程，验证 isVirtual() 与线程命名。 */
    private static void basicVirtualThread() throws InterruptedException {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_BASIC);
        Thread virtualThread = Thread.ofVirtual()
                .name(VT_NAME_PREFIX, VT_NAME_COUNTER_START)
                .start(VirtualThreadDemo::printVirtualThreadInfo);
        // 虚拟线程是守护线程，主线程不 join 会立即退出；join 确保输出完整
        virtualThread.join();
    }

    /** 任务内打印自身信息，体现虚拟线程也是普通 Thread 对象。 */
    private static void printVirtualThreadInfo() {
        Thread current = Thread.currentThread();
        System.out.printf(FORMAT_THREAD_INFO, LABEL_THREAD_INFO, current.getName(), current.isVirtual());
    }

    /** 对比固定平台线程池与虚拟线程执行器处理 IO 密集型任务的墙钟时间。 */
    private static void comparePlatformAndVirtual() {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_COMPARE);
        System.out.printf(FORMAT_STRING_LONG, LABEL_TASK_COUNT, TASK_COUNT);
        System.out.printf(FORMAT_STRING_LONG, LABEL_IO_BLOCK, IO_BLOCK_MILLIS);

        long platformElapsed = runIOIntensiveTasks(() -> Executors.newFixedThreadPool(PLATFORM_POOL_SIZE));
        long virtualElapsed = runIOIntensiveTasks(Executors::newVirtualThreadPerTaskExecutor);

        System.out.printf(FORMAT_MILLIS, LABEL_PLATFORM, platformElapsed);
        System.out.printf(FORMAT_MILLIS, LABEL_VIRTUAL, virtualElapsed);
        // 虚拟线程在 IO 阻塞时卸载载体线程，故耗时接近"单任务阻塞时间"而非"任务数 / 线程数 × 阻塞时间"
        System.out.printf(FORMAT_SPEEDUP, LABEL_SPEEDUP, (double) platformElapsed / virtualElapsed);
    }

    /**
     * 用给定执行器提交一批模拟 IO 阻塞任务，返回墙钟耗时（毫秒）。
     * try-with-resources 调用 ExecutorService.close()，会 shutdown 并等待所有任务完成，绝不泄漏线程。
     */
    private static long runIOIntensiveTasks(Supplier<ExecutorService> executorFactory) {
        long start = System.nanoTime();
        try (ExecutorService executor = executorFactory.get()) {
            for (int i = 0; i < TASK_COUNT; i++) {
                // 不要池化虚拟线程：每个任务一个虚拟线程，由执行器负责创建与回收
                executor.submit(VirtualThreadDemo::simulateIO);
            }
        }
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    /** 用 Thread.sleep 模拟 IO 阻塞；虚拟线程在此处会卸载载体线程。 */
    private static void simulateIO() {
        try {
            Thread.sleep(Duration.ofMillis(IO_BLOCK_MILLIS));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
