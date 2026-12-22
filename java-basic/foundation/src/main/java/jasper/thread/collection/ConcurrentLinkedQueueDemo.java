package jasper.thread.collection;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第七阶段 · JUC 并发集合】ConcurrentLinkedQueue 无锁链表队列。
 *
 * <p>基于 Michael-Scott 无锁队列算法：内部是单向链表，head/tail 指针通过 CAS 推进，
 * 入队、出队全程不加锁，线程挂起或调度延迟都不会阻塞其他线程，因此特别适合高并发且不能接受锁竞争的场景。
 *
 * <p>注意：它是<b>无界</b>队列，没有阻塞方法；offer 永远返回 true，poll 在空时返回 null。
 * 它没有 {@code remainingCapacity()} 的背压能力，生产速度长期大于消费速度时可能耗尽内存，需业务侧自行限流。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ConcurrentLinkedQueueDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "ConcurrentLinkedQueue 演示";

    private static final String SECTION_PEEK = "1. peek 只查看不移除，poll 才会取出元素";
    private static final String SECTION_MPMC = "2. 多生产者 / 多消费者并发 offer-poll（CAS 无锁）";

    private static final String LABEL_PEEK_FIRST = "第一次 peek";
    private static final String LABEL_PEEK_SECOND = "第二次 peek（不变）";
    private static final String LABEL_POLL_RESULT = "poll 取出";
    private static final String LABEL_AFTER_POLL_EMPTY = "取出后队列是否为空";
    private static final String LABEL_CONSUMED = "实际消费总数";
    private static final String LABEL_EXPECTED = "期望消费总数";
    private static final String LABEL_QUEUE_EMPTY = "队列最终是否为空";

    private static final String PRODUCER_THREAD_NAME_PREFIX = "clq-producer-";
    private static final String CONSUMER_THREAD_NAME_PREFIX = "clq-consumer-";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_STRING_INT = "%s：%d%n";

    private static final int PEEK_VALUE = 7;
    private static final int PRODUCER_COUNT = 4;
    private static final int CONSUMER_COUNT = 4;
    private static final int ITEMS_PER_PRODUCER = 1_000;
    private static final int TOTAL_ITEMS = PRODUCER_COUNT * ITEMS_PER_PRODUCER;
    private static final int FIRST_INDEX = 0;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private ConcurrentLinkedQueueDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoPeekAndPoll();
        demoMultiProducerMultiConsumer();
    }

    /** peek 不改变队列，连续两次看到同一个值；poll 才真正移除。 */
    private static void demoPeekAndPoll() {
        printSection(SECTION_PEEK);
        ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();
        queue.offer(PEEK_VALUE);

        printInt(LABEL_PEEK_FIRST, queue.peek());
        printInt(LABEL_PEEK_SECOND, queue.peek());
        printInt(LABEL_POLL_RESULT, queue.poll());
        printString(LABEL_AFTER_POLL_EMPTY, String.valueOf(queue.isEmpty()));
    }

    /** 多写多读场景下，CAS 保证每个元素只被消费一次，总数不丢不重。 */
    private static void demoMultiProducerMultiConsumer() throws InterruptedException {
        printSection(SECTION_MPMC);
        ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();
        AtomicInteger consumedCount = new AtomicInteger(FIRST_INDEX);

        Thread[] producers = new Thread[PRODUCER_COUNT];
        for (int i = FIRST_INDEX; i < PRODUCER_COUNT; i++) {
            producers[i] = new Thread(() -> {
                for (int j = FIRST_INDEX; j < ITEMS_PER_PRODUCER; j++) {
                    queue.offer(j);
                }
            }, PRODUCER_THREAD_NAME_PREFIX + i);
            producers[i].start();
        }

        Thread[] consumers = new Thread[CONSUMER_COUNT];
        for (int i = FIRST_INDEX; i < CONSUMER_COUNT; i++) {
            consumers[i] = new Thread(() -> {
                while (consumedCount.get() < TOTAL_ITEMS) {
                    if (queue.poll() != null) {
                        consumedCount.incrementAndGet();
                    } else {
                        Thread.onSpinWait();
                    }
                }
            }, CONSUMER_THREAD_NAME_PREFIX + i);
            consumers[i].start();
        }

        for (Thread producer : producers) {
            producer.join(JOIN_TIMEOUT_MILLIS);
        }
        for (Thread consumer : consumers) {
            consumer.join(JOIN_TIMEOUT_MILLIS);
        }
        printInt(LABEL_CONSUMED, consumedCount.get());
        printInt(LABEL_EXPECTED, TOTAL_ITEMS);
        printString(LABEL_QUEUE_EMPTY, String.valueOf(queue.isEmpty()));
    }

    private static void printSection(String title) {
        System.out.println(SEPARATOR);
        System.out.println(title);
    }

    private static void printString(String label, String value) {
        System.out.printf(FORMAT_TWO_STRINGS, label, value);
    }

    private static void printInt(String label, int value) {
        System.out.printf(FORMAT_STRING_INT, label, value);
    }
}
