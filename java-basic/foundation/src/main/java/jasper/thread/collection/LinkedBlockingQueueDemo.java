package jasper.thread.collection;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第七阶段 · JUC 并发集合】LinkedBlockingQueue 链表阻塞队列。
 *
 * <p>底层是单向链表，构造时可不传容量（默认 Integer.MAX_VALUE，视为无界），也可显式指定容量变成有界。
 * <p>与 ArrayBlockingQueue 最大的不同是<b>双锁分离</b>：takeLock 保护出队、putLock 保护入队，
 * 生产与消费可以真正并行执行，吞吐更高；代价是链表节点有额外内存开销。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class LinkedBlockingQueueDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "LinkedBlockingQueue 演示";

    private static final String SECTION_UNBOUNDED = "1. 默认构造：链表无界队列";
    private static final String SECTION_BOUNDED = "2. 指定容量：有界队列，满时 offer 返回 false";
    private static final String SECTION_DUAL_LOCK = "3. 双锁分离：多生产者 / 多消费者并发 put-take";

    private static final String LABEL_DEFAULT_REMAINING = "默认队列剩余容量";
    private static final String LABEL_DEFAULT_SIZE = "offer 之后的默认队列大小";
    private static final String LABEL_BOUNDED_REMAINING = "有界队列初始剩余容量";
    private static final String LABEL_BOUNDED_OFFER_FULL = "满队列再次 offer 的返回值";
    private static final String LABEL_BOUNDED_POLL = "poll 取出";
    private static final String LABEL_CONSUMED = "实际消费总数";
    private static final String LABEL_EXPECTED = "期望消费总数";

    private static final String VALUE_FIRST = "A";
    private static final String VALUE_SECOND = "B";
    private static final String VALUE_THIRD = "C";
    private static final String PRODUCER_THREAD_NAME_PREFIX = "lbq-producer-";
    private static final String CONSUMER_THREAD_NAME_PREFIX = "lbq-consumer-";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_STRING_INT = "%s：%d%n";

    private static final int BOUNDED_CAPACITY = 2;
    private static final int UNBOUNDED_OFFER_COUNT = 5;
    private static final int PRODUCER_COUNT = 4;
    private static final int CONSUMER_COUNT = 4;
    private static final int ITEMS_PER_PRODUCER = 500;
    private static final int ITEMS_PER_CONSUMER = 500;
    private static final int TOTAL_ITEMS = CONSUMER_COUNT * ITEMS_PER_CONSUMER;
    private static final int FIRST_INDEX = 0;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private LinkedBlockingQueueDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoUnbounded();
        demoBounded();
        demoDualLock();
    }

    /** 默认构造器容量接近无限，remainingCapacity 返回 Integer.MAX_VALUE。 */
    private static void demoUnbounded() {
        printSection(SECTION_UNBOUNDED);
        LinkedBlockingQueue<String> queue = new LinkedBlockingQueue<>();
        printInt(LABEL_DEFAULT_REMAINING, queue.remainingCapacity());
        for (int i = FIRST_INDEX; i < UNBOUNDED_OFFER_COUNT; i++) {
            queue.offer(VALUE_FIRST + i);
        }
        printInt(LABEL_DEFAULT_SIZE, queue.size());
    }

    /** 显式容量将队列变为有界，填满后 offer 返回 false。 */
    private static void demoBounded() {
        printSection(SECTION_BOUNDED);
        LinkedBlockingQueue<String> queue = new LinkedBlockingQueue<>(BOUNDED_CAPACITY);
        printInt(LABEL_BOUNDED_REMAINING, queue.remainingCapacity());
        queue.offer(VALUE_FIRST);
        queue.offer(VALUE_SECOND);
        printString(LABEL_BOUNDED_OFFER_FULL, String.valueOf(queue.offer(VALUE_THIRD)));
        printString(LABEL_BOUNDED_POLL, String.valueOf(queue.poll()));
    }

    /** 双锁使 put 与 take 可并行；每个消费者固定取 ITEMS_PER_CONSUMER 个，避免多余 take 永久阻塞。 */
    private static void demoDualLock() throws InterruptedException {
        printSection(SECTION_DUAL_LOCK);
        LinkedBlockingQueue<Integer> queue = new LinkedBlockingQueue<>();
        AtomicInteger consumedCount = new AtomicInteger(FIRST_INDEX);

        Thread[] producers = new Thread[PRODUCER_COUNT];
        for (int i = FIRST_INDEX; i < PRODUCER_COUNT; i++) {
            producers[i] = new Thread(() -> {
                for (int j = FIRST_INDEX; j < ITEMS_PER_PRODUCER; j++) {
                    try {
                        queue.put(j);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }, PRODUCER_THREAD_NAME_PREFIX + i);
            producers[i].start();
        }

        Thread[] consumers = new Thread[CONSUMER_COUNT];
        for (int i = FIRST_INDEX; i < CONSUMER_COUNT; i++) {
            consumers[i] = new Thread(() -> {
                for (int j = FIRST_INDEX; j < ITEMS_PER_CONSUMER; j++) {
                    try {
                        queue.take();
                        consumedCount.incrementAndGet();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }, CONSUMER_THREAD_NAME_PREFIX + i);
            consumers[i].start();
        }

        for (Thread producer : producers) {
            await(producer);
        }
        for (Thread consumer : consumers) {
            await(consumer);
        }
        printInt(LABEL_CONSUMED, consumedCount.get());
        printInt(LABEL_EXPECTED, TOTAL_ITEMS);
    }

    /** join 超时兜底：仍未结束则中断线程，避免演示卡死。 */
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

    private static void printInt(String label, int value) {
        System.out.printf(FORMAT_STRING_INT, label, value);
    }
}
