package jasper.thread.collection;

import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;

/**
 * 【第七阶段 · JUC 并发集合】PriorityBlockingQueue 无界优先级阻塞队列。
 *
 * <p>底层是二叉堆数组，元素按自然序（或自定义 Comparator）出队，<b>不保证 FIFO</b>；
 * 它<b>无界</b>，put 永不因容量阻塞，只有 take 会在空队列时阻塞。
 * <p>注意：无界意味着生产过快可能 OOM，且同优先级元素的顺序不保证稳定；迭代遍历不保证有序。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class PriorityBlockingQueueDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "PriorityBlockingQueue 演示";

    private static final String SECTION_NATURAL = "1. 自然排序：poll 取出的总是最小元素";
    private static final String SECTION_UNBOUNDED = "2. 无界队列：put 不会因容量阻塞";
    private static final String SECTION_COMPARATOR = "3. 自定义 Comparator：反转优先级";
    private static final String SECTION_TAKE = "4. take 在空队列时阻塞，由生产者解除阻塞";

    private static final String LABEL_NATURAL_ORDER = "自然序出队结果";
    private static final String LABEL_UNBOUNDED_SIZE = "连续放入后队列大小";
    private static final String LABEL_REVERSE_ORDER = "反转序出队结果";
    private static final String LABEL_TAKER_STATE = "空队列 take 线程状态";
    private static final String LABEL_TAKER_GOT = "阻塞 take 拿到的元素";

    private static final String ELEMENT_SEPARATOR = ",";
    private static final String TAKER_THREAD_NAME = "pbq-taker";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_STRING_INT = "%s：%d%n";

    private static final int VALUE_FIRST = 5;
    private static final int VALUE_SECOND = 1;
    private static final int VALUE_THIRD = 4;
    private static final int VALUE_FOURTH = 2;
    private static final int VALUE_FIFTH = 3;
    private static final int ELEMENT_COUNT = 5;
    private static final int INITIAL_CAPACITY = 11;
    private static final int UNBOUNDED_OFFER_COUNT = 1_000;
    private static final int TAKE_VALUE = 42;
    private static final int FIRST_INDEX = 0;
    private static final long UNBLOCK_DELAY_MILLIS = 100L;
    private static final long JOIN_TIMEOUT_MILLIS = 2_000L;

    private PriorityBlockingQueueDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoNaturalOrder();
        demoUnbounded();
        demoComparator();
        demoTakeBlocks();
    }

    /** 自然序：按 5,1,4,2,3 插入，出队顺序为 1,2,3,4,5。 */
    private static void demoNaturalOrder() {
        printSection(SECTION_NATURAL);
        PriorityBlockingQueue<Integer> queue = new PriorityBlockingQueue<>();
        for (int value : initialValues()) {
            queue.offer(value);
        }
        printString(LABEL_NATURAL_ORDER, drain(queue));
    }

    /** 无界：连续 put 大量元素，队列容量不受限。 */
    private static void demoUnbounded() {
        printSection(SECTION_UNBOUNDED);
        PriorityBlockingQueue<Integer> queue = new PriorityBlockingQueue<>();
        for (int i = FIRST_INDEX; i < UNBOUNDED_OFFER_COUNT; i++) {
            queue.put(i);
        }
        printInt(LABEL_UNBOUNDED_SIZE, queue.size());
    }

    /** 自定义 Comparator.reverseOrder() 后，出队顺序变为从大到小。 */
    private static void demoComparator() {
        printSection(SECTION_COMPARATOR);
        PriorityBlockingQueue<Integer> queue =
                new PriorityBlockingQueue<>(INITIAL_CAPACITY, Comparator.reverseOrder());
        for (int value : initialValues()) {
            queue.offer(value);
        }
        printString(LABEL_REVERSE_ORDER, drain(queue));
    }

    /** take 阻塞演示：取线程先阻塞，主线程延迟 offer 一个元素将其唤醒。 */
    private static void demoTakeBlocks() throws InterruptedException {
        printSection(SECTION_TAKE);
        PriorityBlockingQueue<Integer> queue = new PriorityBlockingQueue<>();
        Thread taker = new Thread(() -> {
            try {
                System.out.printf(FORMAT_TWO_STRINGS, LABEL_TAKER_GOT, String.valueOf(queue.take()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, TAKER_THREAD_NAME);
        taker.start();
        Thread.sleep(UNBLOCK_DELAY_MILLIS);
        printString(LABEL_TAKER_STATE, String.valueOf(taker.getState()));
        queue.offer(TAKE_VALUE);
        await(taker);
    }

    private static int[] initialValues() {
        return new int[]{VALUE_FIRST, VALUE_SECOND, VALUE_THIRD, VALUE_FOURTH, VALUE_FIFTH};
    }

    private static String drain(PriorityBlockingQueue<Integer> queue) {
        StringBuilder result = new StringBuilder();
        for (int i = FIRST_INDEX; i < ELEMENT_COUNT; i++) {
            if (i > FIRST_INDEX) {
                result.append(ELEMENT_SEPARATOR);
            }
            result.append(queue.poll());
        }
        return result.toString();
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
