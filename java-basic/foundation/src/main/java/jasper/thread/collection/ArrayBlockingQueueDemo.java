package jasper.thread.collection;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 【第七阶段 · JUC 并发集合】ArrayBlockingQueue 数组有界阻塞队列。
 *
 * <p>底层是定长数组 + 两个下标指针（takeIndex / putIndex），容量在构造时固定、之后不可变。
 * <p>入队与出队共用<b>同一把 ReentrantLock</b>（配合 notFull / notEmpty 两个 Condition），
 * 因此生产与消费不能真正并行；在高并发下锁竞争会成为瓶颈，这是它与 LinkedBlockingQueue 双锁分离的核心区别。
 * <p>天然 FIFO：元素按入队顺序出队。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ArrayBlockingQueueDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "ArrayBlockingQueue 演示";

    private static final String SECTION_BOUNDED = "1. 数组有界：容量固定、满时 offer 返回 false";
    private static final String SECTION_FIFO = "2. 单锁 + FIFO：并发存取仍按入队顺序出队";

    private static final String LABEL_SIZE = "队列当前大小";
    private static final String LABEL_REMAINING = "剩余容量";
    private static final String LABEL_OFFER_FULL = "满队列再次 offer 的返回值";
    private static final String LABEL_DRAIN_ORDER = "依次 poll 出的元素";
    private static final String LABEL_FIFO_CONSISTENT = "消费顺序是否与入队顺序一致";

    private static final String VALUE_FIRST = "A";
    private static final String VALUE_SECOND = "B";
    private static final String VALUE_THIRD = "C";
    private static final String VALUE_FOURTH = "D";
    private static final String ELEMENT_SEPARATOR = ",";
    private static final String PRODUCER_THREAD_NAME = "abq-producer";
    private static final String CONSUMER_THREAD_NAME = "abq-consumer";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_STRING_INT = "%s：%d%n";

    private static final int CAPACITY = 3;
    private static final int ITEM_COUNT = 100;
    private static final int FIRST_INDEX = 0;
    private static final boolean INITIAL_ORDERED = true;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private ArrayBlockingQueueDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoBounded();
        demoFifo();
    }

    /** 有界性：容量固定为 CAPACITY，填满后 offer 立即返回 false。 */
    private static void demoBounded() {
        printSection(SECTION_BOUNDED);
        ArrayBlockingQueue<String> queue = new ArrayBlockingQueue<>(CAPACITY);
        queue.offer(VALUE_FIRST);
        queue.offer(VALUE_SECOND);
        queue.offer(VALUE_THIRD);

        printInt(LABEL_SIZE, queue.size());
        printInt(LABEL_REMAINING, queue.remainingCapacity());
        printString(LABEL_OFFER_FULL, String.valueOf(queue.offer(VALUE_FOURTH)));

        StringBuilder drained = new StringBuilder();
        while (!queue.isEmpty()) {
            if (drained.length() > FIRST_INDEX) {
                drained.append(ELEMENT_SEPARATOR);
            }
            drained.append(queue.poll());
        }
        printString(LABEL_DRAIN_ORDER, drained.toString());
    }

    /** 生产者与消费者并发运行，消费端按下标校验顺序，验证 FIFO。 */
    private static void demoFifo() throws InterruptedException {
        printSection(SECTION_FIFO);
        ArrayBlockingQueue<Integer> queue = new ArrayBlockingQueue<>(CAPACITY);
        AtomicBoolean ordered = new AtomicBoolean(INITIAL_ORDERED);

        Thread producer = new Thread(() -> {
            for (int i = FIRST_INDEX; i < ITEM_COUNT; i++) {
                try {
                    queue.put(i);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, PRODUCER_THREAD_NAME);

        Thread consumer = new Thread(() -> {
            for (int i = FIRST_INDEX; i < ITEM_COUNT; i++) {
                try {
                    if (queue.take() != i) {
                        ordered.set(false);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, CONSUMER_THREAD_NAME);

        producer.start();
        consumer.start();
        await(producer);
        await(consumer);
        printString(LABEL_FIFO_CONSISTENT, String.valueOf(ordered.get()));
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
