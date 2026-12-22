package jasper.thread.collection;

import java.util.NoSuchElementException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 【第七阶段 · JUC 并发集合】BlockingQueue 接口与操作四象限。
 *
 * <p>BlockingQueue 在 Queue 基础上增加了「阻塞式」存取：队列空时取元素会等待，队列满时存元素会等待，
 * 是生产者-消费者模型最直接的底层支撑。
 *
 * <p>同一类操作按「失败策略」分为四象限：
 * <ul>
 *     <li>抛异常：add / remove / element（失败抛 IllegalStateException / NoSuchElementException）。</li>
 *     <li>返回特殊值：offer / poll / peek（失败返回 false / null）。</li>
 *     <li>无限阻塞：put / take（失败时一直等待，可响应中断）。</li>
 *     <li>超时阻塞：offer(e, t, unit) / poll(t, unit)（等待至超时后返回 false / null）。</li>
 * </ul>
 * <p>本例逐象限演示真实行为；阻塞象限通过辅助线程解除阻塞，并带 join 超时兜底，避免演示卡死。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class BlockingQueueOverviewDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "BlockingQueue 四象限演示";

    private static final String SECTION_THROW = "1. 抛异常：add / remove";
    private static final String SECTION_FALSE = "2. 返回特殊值：offer / poll";
    private static final String SECTION_TIMEOUT = "3. 超时阻塞：offer(e,t,u) / poll(t,u)";
    private static final String SECTION_BLOCK = "4. 无限阻塞：put / take（由辅助线程解除阻塞）";

    private static final String LABEL_ADD_TO_FULL = "满队列 add 结果";
    private static final String LABEL_REMOVE_EMPTY = "空队列 remove 结果";
    private static final String LABEL_OFFER_TO_FULL = "满队列 offer 返回值";
    private static final String LABEL_POLL_FIRST = "首次 poll";
    private static final String LABEL_POLL_EMPTY = "空队列 poll 返回值";
    private static final String LABEL_TIMED_OFFER_FULL = "满队列超时 offer 返回值";
    private static final String LABEL_TIMED_POLL_FIRST = "首次超时 poll";
    private static final String LABEL_TIMED_POLL_EMPTY = "空队列超时 poll 返回值";
    private static final String LABEL_PUTTER_STATE = "满队列 put 线程状态";
    private static final String LABEL_TAKEN_TO_UNBLOCK = "主线程 take 取出的值（释放 put 的空间）";
    private static final String LABEL_TAKER_STATE = "空队列 take 线程状态";
    private static final String LABEL_TAKER_GOT = "阻塞 take 线程拿到的值";

    private static final String VALUE_FIRST = "first";
    private static final String VALUE_SECOND = "second";
    private static final String VALUE_THIRD = "third";
    private static final String NO_EXCEPTION = "未抛异常";
    private static final String PUTTER_THREAD_NAME = "bq-putter";
    private static final String TAKER_THREAD_NAME = "bq-taker";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";

    private static final int CAPACITY = 1;
    private static final long OPERATION_TIMEOUT_MILLIS = 200L;
    private static final long UNBLOCK_DELAY_MILLIS = 100L;
    private static final long JOIN_TIMEOUT_MILLIS = 2_000L;

    private BlockingQueueOverviewDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoThrowStrategy();
        demoFalseStrategy();
        demoTimeoutStrategy();
        demoBlockStrategy();
    }

    /** 抛异常象限：add 满队列抛 IllegalStateException，remove 空队列抛 NoSuchElementException。 */
    private static void demoThrowStrategy() {
        printSection(SECTION_THROW);
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(CAPACITY);
        queue.add(VALUE_FIRST);
        try {
            queue.add(VALUE_SECOND);
            printString(LABEL_ADD_TO_FULL, NO_EXCEPTION);
        } catch (IllegalStateException e) {
            printString(LABEL_ADD_TO_FULL, e.getClass().getSimpleName());
        }

        queue.remove();
        try {
            queue.remove();
            printString(LABEL_REMOVE_EMPTY, NO_EXCEPTION);
        } catch (NoSuchElementException e) {
            printString(LABEL_REMOVE_EMPTY, e.getClass().getSimpleName());
        }
    }

    /** 返回特殊值象限：offer 满队列返回 false，poll 空队列返回 null。 */
    private static void demoFalseStrategy() {
        printSection(SECTION_FALSE);
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(CAPACITY);
        queue.offer(VALUE_FIRST);
        printString(LABEL_OFFER_TO_FULL, String.valueOf(queue.offer(VALUE_SECOND)));
        printString(LABEL_POLL_FIRST, String.valueOf(queue.poll()));
        printString(LABEL_POLL_EMPTY, String.valueOf(queue.poll()));
    }

    /** 超时象限：等待指定时长仍无法满足则返回失败值，不会永久挂起。 */
    private static void demoTimeoutStrategy() throws InterruptedException {
        printSection(SECTION_TIMEOUT);
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(CAPACITY);
        queue.offer(VALUE_FIRST);
        printString(LABEL_TIMED_OFFER_FULL,
                String.valueOf(queue.offer(VALUE_SECOND, OPERATION_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)));
        printString(LABEL_TIMED_POLL_FIRST,
                String.valueOf(queue.poll(OPERATION_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)));
        printString(LABEL_TIMED_POLL_EMPTY,
                String.valueOf(queue.poll(OPERATION_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)));
    }

    /** 阻塞象限：put/take 在条件不满足时等待，由主线程操作队列解除阻塞。 */
    private static void demoBlockStrategy() throws InterruptedException {
        printSection(SECTION_BLOCK);
        BlockingQueue<String> fullQueue = new ArrayBlockingQueue<>(CAPACITY);
        fullQueue.put(VALUE_FIRST);
        Thread putter = new Thread(() -> {
            try {
                fullQueue.put(VALUE_SECOND);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, PUTTER_THREAD_NAME);
        putter.start();
        Thread.sleep(UNBLOCK_DELAY_MILLIS);
        printString(LABEL_PUTTER_STATE, String.valueOf(putter.getState()));
        printString(LABEL_TAKEN_TO_UNBLOCK, fullQueue.take());
        await(putter);

        BlockingQueue<String> emptyQueue = new ArrayBlockingQueue<>(CAPACITY);
        Thread taker = new Thread(() -> {
            try {
                printString(LABEL_TAKER_GOT, emptyQueue.take());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, TAKER_THREAD_NAME);
        taker.start();
        Thread.sleep(UNBLOCK_DELAY_MILLIS);
        printString(LABEL_TAKER_STATE, String.valueOf(taker.getState()));
        emptyQueue.offer(VALUE_THIRD);
        await(taker);
    }

    /** join 超时兜底：若辅助线程仍未结束则中断它，保证演示一定能收尾。 */
    private static void await(Thread thread) throws InterruptedException {
        thread.join(JOIN_TIMEOUT_MILLIS);
        if (thread.isAlive()) {
            thread.interrupt();
            thread.join(JOIN_TIMEOUT_MILLIS);
        }
    }

    private static void printSection(String title) {
        System.out.println(SEPARATOR);
        System.out.println(title);
    }

    private static void printString(String label, String value) {
        System.out.printf(FORMAT_TWO_STRINGS, label, value);
    }
}
