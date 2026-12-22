package jasper.thread.collection;

import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

/**
 * 【第七阶段 · JUC 并发集合】DelayQueue 延迟阻塞队列。
 *
 * <p>元素必须实现 {@link Delayed}：{@code getDelay(unit)} 返回剩余延迟（<=0 表示到期），
 * {@code compareTo(other)} 按到期时间排序。队列内部用 PriorityQueue 存储，只有到期元素才能被 take/poll 取出。
 *
 * <p>典型场景：延迟任务调度（订单超时未支付自动关闭、缓存过期清理、重试退避）。
 * take() 在队首任务未到期时阻塞；poll() 在队首未到期时立即返回 null。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class DelayQueueDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "DelayQueue 演示";

    private static final String SECTION_TAKE_ORDER = "1. take 按到期时间排序，而非插入顺序";
    private static final String SECTION_POLL = "2. poll 在队首未到期时立即返回 null";

    private static final String LABEL_POLL_BEFORE_EXPIRY = "未到期时 poll 返回值";

    private static final String TASK_SHORT_NAME = "short-50ms";
    private static final String TASK_MEDIUM_NAME = "medium-100ms";
    private static final String TASK_LONG_NAME = "long-200ms";
    private static final String TASK_POLL_NAME = "poll-check-300ms";

    private static final String FORMAT_TASK_TAKEN = "take：%s，距开始耗时 %d ms%n";
    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";

    private static final long SHORT_DELAY_MILLIS = 50L;
    private static final long MEDIUM_DELAY_MILLIS = 100L;
    private static final long LONG_DELAY_MILLIS = 200L;
    private static final long POLL_CHECK_DELAY_MILLIS = 300L;
    private static final int DELAYED_TASK_COUNT = 3;
    private static final int FIRST_INDEX = 0;

    private DelayQueueDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoTakeByExpiry();
        demoPollBeforeExpiry();
    }

    /** 故意按「长、短、中」插入，take 仍按「短、中、长」的到期顺序返回。 */
    private static void demoTakeByExpiry() throws InterruptedException {
        printSection(SECTION_TAKE_ORDER);
        long startNanos = System.nanoTime();
        DelayQueue<DelayedTask> queue = new DelayQueue<>();
        queue.offer(new DelayedTask(TASK_LONG_NAME, LONG_DELAY_MILLIS));
        queue.offer(new DelayedTask(TASK_SHORT_NAME, SHORT_DELAY_MILLIS));
        queue.offer(new DelayedTask(TASK_MEDIUM_NAME, MEDIUM_DELAY_MILLIS));

        for (int i = FIRST_INDEX; i < DELAYED_TASK_COUNT; i++) {
            DelayedTask task = queue.take();
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
            System.out.printf(FORMAT_TASK_TAKEN, task.name(), elapsedMillis);
        }
    }

    /** 队首任务尚未到期时 poll 不等待，直接返回 null。 */
    private static void demoPollBeforeExpiry() {
        printSection(SECTION_POLL);
        DelayQueue<DelayedTask> queue = new DelayQueue<>();
        queue.offer(new DelayedTask(TASK_POLL_NAME, POLL_CHECK_DELAY_MILLIS));
        System.out.printf(FORMAT_TWO_STRINGS, LABEL_POLL_BEFORE_EXPIRY, String.valueOf(queue.poll()));
    }

    /** 延迟任务：记录绝对到期时间，getDelay 返回剩余时长，compareTo 按到期时间排序。 */
    private static final class DelayedTask implements Delayed {

        private final String name;
        private final long expireAtNanos;

        private DelayedTask(String name, long delayMillis) {
            this.name = name;
            this.expireAtNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(delayMillis);
        }

        @Override
        public long getDelay(TimeUnit unit) {
            return unit.convert(expireAtNanos - System.nanoTime(), TimeUnit.NANOSECONDS);
        }

        @Override
        public int compareTo(Delayed other) {
            return Long.compare(this.expireAtNanos, ((DelayedTask) other).expireAtNanos);
        }

        private String name() {
            return name;
        }
    }

    private static void printSection(String title) {
        System.out.println(SEPARATOR);
        System.out.println(title);
    }
}
