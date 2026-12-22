package jasper.thread.advanced;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.TimeUnit;

/**
 * 【第八阶段 · 高级并发与 JVM】ForkJoinPool 分治思想与工作窃取。
 *
 * <p>ForkJoinPool 是"分治（Divide and Conquer）"模型的线程池：把一个大任务不断拆成小任务，
 * <ul>
 *     <li><b>Fork</b>：把子任务<b>异步</b>提交到当前工作线程的双端队列（deque）尾部，不阻塞。</li>
 *     <li><b>Join</b>：阻塞等待子任务完成并合并结果；若发现目标任务已被其他线程窃取，
 *         当前线程会主动帮忙执行被窃取链上的任务，避免空等（work-stealing 的辅助机制）。</li>
 * </ul>
 * <p>两类任务：{@link RecursiveTask}{@code <V>} 有返回值，{@link RecursiveAction} 无返回值。
 * <p><b>工作窃取（Work Stealing）</b>：每个工作线程维护自己的双端队列，自己从<b>头部</b>取任务；
 * 队列空了就从其他线程队列的<b>尾部</b>"偷"一个任务。头尾分离降低了竞争，且偷来的往往是较大、
 * 较早拆出的任务，进一步减少通信开销。
 * <p>本类用 RecursiveTask 演示"分治求和"，用 RecursiveAction 演示"并行数组自增"，并在最后打印
 * ForkJoinPool 指标（parallelism / poolSize / activeThreadCount / stealCount）以观察工作窃取。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ForkJoinPoolDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "ForkJoinPool 分治与工作窃取";
    private static final String SUBTITLE_SUM = "1) RecursiveTask：分治求和（有返回值）";
    private static final String SUBTITLE_INCREMENT = "2) RecursiveAction：并行数组自增（无返回值）";
    private static final String SUBTITLE_METRICS = "3) ForkJoinPool 运行指标（观察工作窃取）";
    private static final String LABEL_RESULT = "求和结果";
    private static final String LABEL_EXPECTED = "期望值";
    private static final String LABEL_VERIFY = "结果校验";
    private static final String LABEL_ARRAY_VERIFY = "数组自增校验";
    private static final String LABEL_PARALLELISM = "并行度 parallelism";
    private static final String LABEL_POOL_SIZE = "工作线程数 poolSize";
    private static final String LABEL_ACTIVE_COUNT = "活跃线程数 activeThreadCount";
    private static final String LABEL_STEAL_COUNT = "窃取次数 stealCount";
    private static final String LABEL_QUEUED_TASK = "排队任务数 queuedTaskCount";
    private static final String VERIFY_PASS = "正确";
    private static final String VERIFY_FAIL = "错误";
    private static final String SHUTDOWN_TIMEOUT = "警告：ForkJoinPool 未在超时时间内终止";
    private static final String FORMAT_TITLE = "%n%s%n%s%n%s%n";
    private static final String FORMAT_SUBTITLE = "%n%s%n";
    private static final String FORMAT_STRING_LONG = "%s：%d%n";
    private static final String FORMAT_STRING_BOOLEAN = "%s：%s%n";

    private static final long SUM_START = 1L;
    private static final long SUM_END = 200_000L;
    private static final long SUM_THRESHOLD = 10_000L;
    private static final int ARRAY_FROM_INDEX = 0;
    private static final int ARRAY_LENGTH = 200_000;
    private static final int INCREMENT_THRESHOLD = 10_000;
    private static final long INCREMENT_VALUE = 1L;
    private static final int SPLIT_PARTS = 2;
    private static final long SUM_FORMULA_DIVISOR = 2L;
    private static final int POOL_PARALLELISM = 4;
    private static final long AWAIT_TERMINATION_SECONDS = 30L;

    private ForkJoinPoolDemo() {
    }

    public static void main(String[] args) {
        System.out.printf(FORMAT_TITLE, SEPARATOR, TITLE, SEPARATOR);

        // 显式管理生命周期：try/finally 保证 shutdown + awaitTermination，绝不泄漏线程
        ForkJoinPool pool = new ForkJoinPool(POOL_PARALLELISM);
        try {
            runSumTask(pool);
            runIncrementAction(pool);
            printPoolMetrics(pool);
        } finally {
            shutdownAndAwait(pool);
        }
    }

    /** 有返回值的分治：fork 左半部、当前线程 compute 右半部、join 汇总。 */
    private static void runSumTask(ForkJoinPool pool) {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_SUM);
        long result = pool.invoke(new SumTask(SUM_START, SUM_END));
        long expected = SUM_END * (SUM_END + 1L) / SUM_FORMULA_DIVISOR;
        System.out.printf(FORMAT_STRING_LONG, LABEL_RESULT, result);
        System.out.printf(FORMAT_STRING_LONG, LABEL_EXPECTED, expected);
        System.out.printf(FORMAT_STRING_BOOLEAN, LABEL_VERIFY, result == expected ? VERIFY_PASS : VERIFY_FAIL);
    }

    /** 无返回值的分治：invokeAll 等价于 fork 左半部 + compute 右半部 + join。 */
    private static void runIncrementAction(ForkJoinPool pool) {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_INCREMENT);
        long[] array = new long[ARRAY_LENGTH];
        pool.invoke(new IncrementAction(array, ARRAY_FROM_INDEX, ARRAY_LENGTH));
        boolean allIncremented = true;
        for (long value : array) {
            if (value != INCREMENT_VALUE) {
                allIncremented = false;
                break;
            }
        }
        System.out.printf(FORMAT_STRING_BOOLEAN, LABEL_ARRAY_VERIFY,
                allIncremented ? VERIFY_PASS : VERIFY_FAIL);
    }

    /** 打印 ForkJoinPool 指标；stealCount > 0 说明确实发生过工作窃取。 */
    private static void printPoolMetrics(ForkJoinPool pool) {
        System.out.printf(FORMAT_SUBTITLE, SUBTITLE_METRICS);
        System.out.printf(FORMAT_STRING_LONG, LABEL_PARALLELISM, pool.getParallelism());
        System.out.printf(FORMAT_STRING_LONG, LABEL_POOL_SIZE, pool.getPoolSize());
        System.out.printf(FORMAT_STRING_LONG, LABEL_ACTIVE_COUNT, pool.getActiveThreadCount());
        System.out.printf(FORMAT_STRING_LONG, LABEL_STEAL_COUNT, pool.getStealCount());
        System.out.printf(FORMAT_STRING_LONG, LABEL_QUEUED_TASK, pool.getQueuedTaskCount());
    }

    private static void shutdownAndAwait(ForkJoinPool pool) {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(AWAIT_TERMINATION_SECONDS, TimeUnit.SECONDS)) {
                System.out.println(SHUTDOWN_TIMEOUT);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 有返回值的分治任务：对 [start, end] 区间求和。 */
    private static final class SumTask extends RecursiveTask<Long> {

        private static final long serialVersionUID = 1L;

        private final long start;
        private final long end;

        private SumTask(long start, long end) {
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            if (end - start <= SUM_THRESHOLD) {
                long sum = 0L;
                for (long i = start; i <= end; i++) {
                    sum += i;
                }
                return sum;
            }
            long mid = start + (end - start) / SPLIT_PARTS;
            SumTask left = new SumTask(start, mid);
            SumTask right = new SumTask(mid + 1L, end);
            // left 异步提交（可被窃取）；right 当前线程同步执行；join 时若被窃取则帮忙执行
            left.fork();
            long rightResult = right.compute();
            long leftResult = left.join();
            return leftResult + rightResult;
        }
    }

    /** 无返回值的分治任务：对数组 [from, to) 区间每个元素加 1。 */
    private static final class IncrementAction extends RecursiveAction {

        private static final long serialVersionUID = 1L;

        private final long[] array;
        private final int from;
        private final int to;

        private IncrementAction(long[] array, int from, int to) {
            this.array = array;
            this.from = from;
            this.to = to;
        }

        @Override
        protected void compute() {
            if (to - from <= INCREMENT_THRESHOLD) {
                for (int i = from; i < to; i++) {
                    array[i] += INCREMENT_VALUE;
                }
                return;
            }
            int mid = from + (to - from) / SPLIT_PARTS;
            // invokeAll(a, b) 内部：fork(a) + b.compute() + a.join()
            invokeAll(new IncrementAction(array, from, mid),
                    new IncrementAction(array, mid, to));
        }
    }
}
