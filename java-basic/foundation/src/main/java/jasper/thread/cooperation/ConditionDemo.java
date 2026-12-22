package jasper.thread.cooperation;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 【第五阶段 · 线程协作与并发工具】Condition 精准唤醒。
 *
 * <p>{@link Condition} 由 {@link ReentrantLock#newCondition()} 创建，必须持有锁才能调用
 * {@code await()} / {@code signal()} / {@code signalAll()}，否则抛 {@link IllegalMonitorStateException}。
 * {@code await()} 会释放锁并进入该 Condition 专属的等待队列，被唤醒后同样要重新竞争锁。
 *
 * <p>与 {@code wait/notify} 最大的区别是<b>精准唤醒</b>：一把锁可以创建多个 Condition，每个 Condition 维护独立的等待队列。
 * 本例用 {@code notFull} 管生产者、{@code notEmpty} 管消费者：生产者 {@code signalAll(notEmpty)} 只会唤醒消费者，
 * 不会误唤醒同样在等待的生产者，避免了 notifyAll「一锅端」带来的无效竞争。
 *
 * <p>同样使用 {@code while} 检查条件 + 带超时的 {@code await(...)}，防止虚假唤醒与永久挂起。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ConditionDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "Condition 精准唤醒生产者-消费者";

    private static final int BUFFER_CAPACITY = 4;
    private static final int ITEM_COUNT = 10;
    private static final int FIRST_ITEM = 1;
    private static final int CONSUMER_COUNT = 2;
    private static final int NO_MORE_ITEM = -1;
    private static final long AWAIT_TIMEOUT_MILLIS = 1_000L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;
    private static final long WORK_SLEEP_MILLIS = 20L;

    private static final String PRODUCER_THREAD_NAME = "producer";
    private static final String CONSUMER_THREAD_NAME_PREFIX = "consumer-";
    private static final String LABEL_PRODUCED = "生产";
    private static final String LABEL_CONSUMED = "消费";
    private static final String LABEL_RESULT = "消费结果（实际/期望）";

    private static final String FORMAT_ITEM = "%s[%s] 第 %d 件%n";
    private static final String FORMAT_RESULT = "%s：%d / %d%n";
    private static final String FORMAT_EXIT = "%s：协作结束%n";

    private static final ReentrantLock LOCK = new ReentrantLock();
    private static final Condition NOT_FULL = LOCK.newCondition();
    private static final Condition NOT_EMPTY = LOCK.newCondition();
    private static final Queue<Integer> QUEUE = new ArrayDeque<>();
    private static boolean producing = true;

    private ConditionDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        AtomicInteger consumedCount = new AtomicInteger();

        Thread producer = new Thread(() -> produce(), PRODUCER_THREAD_NAME);
        producer.start();

        Thread[] consumers = new Thread[CONSUMER_COUNT];
        for (int i = 0; i < CONSUMER_COUNT; i++) {
            consumers[i] = new Thread(() -> consume(consumedCount), CONSUMER_THREAD_NAME_PREFIX + i);
            consumers[i].start();
        }

        producer.join(JOIN_TIMEOUT_MILLIS);
        for (Thread consumer : consumers) {
            consumer.join(JOIN_TIMEOUT_MILLIS);
        }
        System.out.printf(FORMAT_RESULT, LABEL_RESULT, consumedCount.get(), ITEM_COUNT);
    }

    /** 生产者：队列满时在 notFull 上等待，写入后只唤醒等待 notEmpty 的消费者。 */
    private static void produce() {
        try {
            for (int item = FIRST_ITEM; item <= ITEM_COUNT; item++) {
                LOCK.lock();
                try {
                    while (QUEUE.size() == BUFFER_CAPACITY) {
                        NOT_FULL.await(AWAIT_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
                    }
                    QUEUE.offer(item);
                    NOT_EMPTY.signalAll();
                } finally {
                    LOCK.unlock();
                }
                System.out.printf(FORMAT_ITEM, Thread.currentThread().getName(), LABEL_PRODUCED, item);
                Thread.sleep(WORK_SLEEP_MILLIS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            stopProducing();
        }
    }

    /** 消费者：队列空时在 notEmpty 上等待，取走后只唤醒等待 notFull 的生产者。 */
    private static void consume(AtomicInteger consumedCount) {
        while (consumedCount.get() < ITEM_COUNT) {
            try {
                int item = take();
                if (item == NO_MORE_ITEM) {
                    break;
                }
                consumedCount.incrementAndGet();
                System.out.printf(FORMAT_ITEM, Thread.currentThread().getName(), LABEL_CONSUMED, item);
                Thread.sleep(WORK_SLEEP_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.printf(FORMAT_EXIT, Thread.currentThread().getName());
    }

    /** 从缓冲区取一件商品；生产结束且缓冲区为空时返回结束哨兵。 */
    private static int take() throws InterruptedException {
        LOCK.lock();
        try {
            while (QUEUE.isEmpty() && producing) {
                NOT_EMPTY.await(AWAIT_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
            }
            if (QUEUE.isEmpty()) {
                return NO_MORE_ITEM;
            }
            int item = QUEUE.poll();
            NOT_FULL.signalAll();
            return item;
        } finally {
            LOCK.unlock();
        }
    }

    /** 关闭生产并唤醒所有消费者，使它们能检查到「生产结束且队列为空」的退出条件。 */
    private static void stopProducing() {
        LOCK.lock();
        try {
            producing = false;
            NOT_EMPTY.signalAll();
        } finally {
            LOCK.unlock();
        }
    }
}
