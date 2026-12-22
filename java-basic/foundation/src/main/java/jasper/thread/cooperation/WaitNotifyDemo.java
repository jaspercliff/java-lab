package jasper.thread.cooperation;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 【第五阶段 · 线程协作与并发工具】wait / notify / notifyAll 经典协作。
 *
 * <p>三者都是 {@link Object} 的 final 方法，必须在 {@code synchronized} 内、持有对象监视器时调用，否则抛
 * {@link IllegalMonitorStateException}。
 *
 * <p>标准范式（经典三部曲）：<b>判断条件用 while、修改条件、唤醒等待者</b>。
 * <ul>
 *     <li>{@code wait()}：释放锁并进入 WaitSet，被唤醒后重新竞争锁，拿到锁后从上次位置继续执行。</li>
 *     <li>{@code notify()}：随机唤醒 WaitSet 中<b>一个</b>线程；{@code notifyAll()} 唤醒<b>全部</b>，它们回到 EntryList 重新竞争。</li>
 *     <li>必须用 {@code while} 而非 {@code if} 检查条件，因为存在<b>虚假唤醒</b>以及被唤醒后条件被其他线程再次改变的情况。</li>
 * </ul>
 *
 * <p>本例用有界缓冲区演示生产者-消费者：生产者生产 {@link #ITEM_COUNT} 件商品后关闭生产，两个消费者取完即退出。
 * 所有 {@code wait()} 均带超时作为兜底，避免极端情况下永久挂起导致程序无法结束。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class WaitNotifyDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "wait / notify / notifyAll 生产者-消费者";

    private static final int BUFFER_CAPACITY = 4;
    private static final int ITEM_COUNT = 12;
    private static final int FIRST_ITEM = 1;
    private static final int CONSUMER_COUNT = 2;
    private static final int NO_MORE_ITEM = -1;
    private static final long WAIT_TIMEOUT_MILLIS = 1_000L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;
    private static final long PRODUCE_SLEEP_MILLIS = 20L;
    private static final long CONSUME_SLEEP_MILLIS = 30L;

    private static final String PRODUCER_THREAD_NAME = "producer";
    private static final String CONSUMER_THREAD_NAME_PREFIX = "consumer-";
    private static final String LABEL_PRODUCED = "生产";
    private static final String LABEL_CONSUMED = "消费";
    private static final String LABEL_RESULT = "消费结果（实际/期望）";

    private static final String FORMAT_ITEM = "%s[%s] 第 %d 件%n";
    private static final String FORMAT_RESULT = "%s：%d / %d%n";
    private static final String FORMAT_EXIT = "%s：协作结束%n";

    private WaitNotifyDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        Storage storage = new Storage();
        AtomicInteger consumedCount = new AtomicInteger();

        Thread producer = new Thread(() -> produce(storage), PRODUCER_THREAD_NAME);
        producer.start();

        Thread[] consumers = new Thread[CONSUMER_COUNT];
        for (int i = 0; i < CONSUMER_COUNT; i++) {
            consumers[i] = new Thread(() -> consume(storage, consumedCount), CONSUMER_THREAD_NAME_PREFIX + i);
            consumers[i].start();
        }

        // 所有等待都带超时，join 也设上限，确保 main 一定能退出
        producer.join(JOIN_TIMEOUT_MILLIS);
        for (Thread consumer : consumers) {
            consumer.join(JOIN_TIMEOUT_MILLIS);
        }
        System.out.printf(FORMAT_RESULT, LABEL_RESULT, consumedCount.get(), ITEM_COUNT);
    }

    /** 生产者：循环写入商品，结束后务必在 finally 中关闭生产并唤醒等待者。 */
    private static void produce(Storage storage) {
        try {
            for (int item = FIRST_ITEM; item <= ITEM_COUNT; item++) {
                storage.put(item);
                System.out.printf(FORMAT_ITEM, Thread.currentThread().getName(), LABEL_PRODUCED, item);
                Thread.sleep(PRODUCE_SLEEP_MILLIS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            storage.stopProducing();
        }
    }

    /** 消费者：只要尚未取完就持续消费，取到结束哨兵后退出。 */
    private static void consume(Storage storage, AtomicInteger consumedCount) {
        while (consumedCount.get() < ITEM_COUNT) {
            try {
                int item = storage.take();
                if (item == NO_MORE_ITEM) {
                    break;
                }
                consumedCount.incrementAndGet();
                System.out.printf(FORMAT_ITEM, Thread.currentThread().getName(), LABEL_CONSUMED, item);
                Thread.sleep(CONSUME_SLEEP_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.printf(FORMAT_EXIT, Thread.currentThread().getName());
    }

    /** 有界缓冲区：共享条件是「队列不满」与「队列不空」，所有读写都在同一把监视器锁下。 */
    private static final class Storage {

        private final Queue<Integer> queue = new ArrayDeque<>();
        private boolean producing = true;

        synchronized void put(int item) throws InterruptedException {
            // 用 while 而非 if：虚假唤醒或条件被其他线程改变时必须重新检查
            while (queue.size() == BUFFER_CAPACITY) {
                wait(WAIT_TIMEOUT_MILLIS);
            }
            queue.offer(item);
            // 写入后唤醒全部等待者；它们回到 EntryList 竞争锁，再重新检查条件
            notifyAll();
        }

        synchronized int take() throws InterruptedException {
            while (queue.isEmpty() && producing) {
                wait(WAIT_TIMEOUT_MILLIS);
            }
            if (queue.isEmpty()) {
                return NO_MORE_ITEM;
            }
            int item = queue.poll();
            // 取走元素后腾出空位，唤醒可能正在等待「队列不满」的生产者
            notifyAll();
            return item;
        }

        synchronized void stopProducing() {
            producing = false;
            notifyAll();
        }
    }
}
