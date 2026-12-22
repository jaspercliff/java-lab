package jasper.thread.collection;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 【第七阶段 · JUC 并发集合】CopyOnWriteArrayList 写时复制列表。
 *
 * <p>原理：内部持有一个 volatile 数组，写操作（add/set/remove）时先整体复制一份新数组，
 * 在新数组上完成修改，再用 {@code volatile} 写把引用指向新数组。因此读操作不加锁、直接与写操作并发，
 * 而写操作之间靠互斥锁串行化。
 *
 * <p>代价与适用：每次写都要复制整个数组，写越频繁、数组越大开销越高，仅适合<b>读多写少</b>（如监听器列表、配置快照）。
 *
 * <p>一致性：迭代器拿到的是创建那一刻的数组快照，遍历期间不受后续修改影响（弱一致性），
 * 因此天然不会抛 ConcurrentModificationException，但也**看不到**迭代开始后的新元素。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class CopyOnWriteArrayListDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "CopyOnWriteArrayList 演示";

    private static final String SECTION_SNAPSHOT = "1. 快照迭代器：弱一致性，看不到迭代后的新增元素";
    private static final String SECTION_SAFE_ITERATION = "2. 并发遍历时写：迭代器不抛 ConcurrentModificationException";
    private static final String SECTION_ARRAYLIST_CME = "3. 对照：普通 ArrayList 并发修改会快速失败";

    private static final String LABEL_LIST_AFTER_ADD = "add 之后的列表内容";
    private static final String LABEL_SNAPSHOT_SEEN_COUNT = "之前创建的迭代器看到的元素数";
    private static final String LABEL_COW_ITERATED = "COW 迭代器遍历到的元素数（快照）";
    private static final String LABEL_COW_FINAL_SIZE = "COW 列表最终大小";
    private static final String LABEL_COW_EXCEPTION = "COW 并发遍历是否抛异常";
    private static final String LABEL_ARRAYLIST_EXCEPTION = "ArrayList 并发遍历结果";

    private static final String ELEMENT_FIRST = "A";
    private static final String ELEMENT_SECOND = "B";
    private static final String ELEMENT_THIRD = "C";
    private static final String ELEMENT_PREFIX = "added-";
    private static final String NO_EXCEPTION = "未抛出异常";
    private static final String COW_READER_THREAD_NAME = "cow-reader";
    private static final String COW_WRITER_THREAD_NAME = "cow-writer";
    private static final String ARRAYLIST_WRITER_THREAD_NAME = "arraylist-writer";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_STRING_INT = "%s：%d%n";

    private static final int COW_ADD_COUNT = 20;
    private static final int ARRAYLIST_ADD_COUNT = 20;
    private static final long ITERATE_SLEEP_MILLIS = 5L;
    private static final long ADD_SLEEP_MILLIS = 1L;
    private static final long JOIN_TIMEOUT_MILLIS = 2_000L;

    private CopyOnWriteArrayListDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoSnapshotIterator();
        demoConcurrentIteration();
        demoArrayListFastFail();
    }

    /** 迭代器持有旧数组引用，新增元素后旧迭代器仍只看到创建时的元素。 */
    private static void demoSnapshotIterator() {
        printSection(SECTION_SNAPSHOT);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>(List.of(ELEMENT_FIRST, ELEMENT_SECOND));
        Iterator<String> iterator = list.iterator();
        list.add(ELEMENT_THIRD);

        printString(LABEL_LIST_AFTER_ADD, list.toString());
        int seenCount = 0;
        while (iterator.hasNext()) {
            iterator.next();
            seenCount++;
        }
        printInt(LABEL_SNAPSHOT_SEEN_COUNT, seenCount);
    }

    /** 读线程慢慢遍历，写线程同时追加，读线程安全走完且只能看到快照。 */
    private static void demoConcurrentIteration() throws InterruptedException {
        printSection(SECTION_SAFE_ITERATION);
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>(List.of(ELEMENT_FIRST, ELEMENT_SECOND));

        Thread reader = new Thread(() -> {
            int seenCount = 0;
            for (String ignored : list) {
                seenCount++;
                sleepQuietly(ITERATE_SLEEP_MILLIS);
            }
            printInt(LABEL_COW_ITERATED, seenCount);
        }, COW_READER_THREAD_NAME);

        Thread writer = new Thread(() -> {
            for (int i = 0; i < COW_ADD_COUNT; i++) {
                list.add(ELEMENT_PREFIX + i);
            }
        }, COW_WRITER_THREAD_NAME);

        reader.start();
        writer.start();
        reader.join(JOIN_TIMEOUT_MILLIS);
        writer.join(JOIN_TIMEOUT_MILLIS);
        printString(LABEL_COW_EXCEPTION, NO_EXCEPTION);
        printInt(LABEL_COW_FINAL_SIZE, list.size());
    }

    /** 对照实验：ArrayList 的迭代器是 fail-fast，并发修改会抛 ConcurrentModificationException。 */
    private static void demoArrayListFastFail() throws InterruptedException {
        printSection(SECTION_ARRAYLIST_CME);
        List<String> list = new ArrayList<>(List.of(ELEMENT_FIRST, ELEMENT_SECOND));

        Thread writer = new Thread(() -> {
            for (int i = 0; i < ARRAYLIST_ADD_COUNT; i++) {
                list.add(ELEMENT_PREFIX + i);
                sleepQuietly(ADD_SLEEP_MILLIS);
            }
        }, ARRAYLIST_WRITER_THREAD_NAME);
        writer.start();

        try {
            for (String ignored : list) {
                sleepQuietly(ITERATE_SLEEP_MILLIS);
            }
            printString(LABEL_ARRAYLIST_EXCEPTION, NO_EXCEPTION);
        } catch (ConcurrentModificationException e) {
            printString(LABEL_ARRAYLIST_EXCEPTION, e.getClass().getSimpleName());
        }
        writer.join(JOIN_TIMEOUT_MILLIS);
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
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
