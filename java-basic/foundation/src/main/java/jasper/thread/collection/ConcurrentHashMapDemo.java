package jasper.thread.collection;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 【第七阶段 · JUC 并发集合】ConcurrentHashMap 高并发哈希表。
 *
 * <p>结构演进：JDK 7 采用「Segment 分段锁 + HashEntry 数组 + 链表」，每段一把锁，并发度等于 Segment 数量；
 * JDK 8 起废弃 Segment，改为「Node 数组 + 链表/红黑树」，锁的粒度细化到每个桶（bin）：
 * <ul>
 *     <li>空桶插入用 CAS（casTabAt）无锁完成，避免加锁开销。</li>
 *     <li>非空桶只 synchronized 锁住桶的头节点，不同桶之间互不影响，并发度≈数组长度。</li>
 *     <li>链表长度达到 TREEIFY_THRESHOLD（8）且数组容量不小于 MIN_TREEIFY_CAPACITY（64）时转为红黑树，把查找从 O(n) 降为 O(log n)。</li>
 *     <li>扩容（transfer）时其余线程可协助迁移，通过 ForwardingNode 标识正在迁移的桶。</li>
 * </ul>
 * <p>不允许 null key/value：null 会使 get() 的「不存在」与「值为 null」二义，且并发下无法用 CAS 区分空桶与正在初始化的桶（ReservationNode）。
 *
 * <p>复合操作：putIfAbsent / compute / computeIfAbsent / merge 等由 Map 默认接口与 CHM 重写保证「检查 + 写入」整体原子，
 * 可替代手动的「先 get 再 put」这类在并发下会丢失更新的写法。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ConcurrentHashMapDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "ConcurrentHashMap 演示";

    private static final String SECTION_CONCURRENT_WRITE = "1. 多线程并发写入（分段/分桶无锁化）";
    private static final String SECTION_NULL = "2. 不允许 null key / null value";
    private static final String SECTION_CONCURRENCY_LEVEL = "3. 构造参数：初始容量 / 负载因子 / 并发度";
    private static final String SECTION_COMPOUND = "4. 复合操作原子性：putIfAbsent / compute";

    private static final String LABEL_FINAL_SIZE = "最终元素个数";
    private static final String LABEL_EXPECTED_SIZE = "期望元素个数";
    private static final String LABEL_NULL_KEY = "put(null, value) 抛出异常";
    private static final String LABEL_NULL_VALUE = "put(key, null) 抛出异常";
    private static final String LABEL_CONCURRENCY_LEVEL = "构造传入的 concurrencyLevel（JDK8+ 仅作初始容量提示）";
    private static final String LABEL_PUT_IF_ABSENT_FIRST = "首次 putIfAbsent 返回（应为 null）";
    private static final String LABEL_PUT_IF_ABSENT_SECOND = "再次 putIfAbsent 返回（应为原值）";
    private static final String LABEL_ATOMIC_COUNTER = "compute 原子累加结果";
    private static final String LABEL_RACY_COUNTER = "非原子 get+put 累加结果（可能丢失更新）";
    private static final String LABEL_EXPECTED_COUNTER = "期望累加结果";

    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_COUNTER = "counter";
    private static final String VALUE_JAVA = "java";
    private static final String VALUE_RUST = "rust";
    private static final String KEY_PREFIX = "key-";
    private static final String KEY_SEPARATOR = "-";
    private static final String WRITER_THREAD_NAME_PREFIX = "chm-writer-";
    private static final String COMPUTE_THREAD_NAME_PREFIX = "chm-compute-";

    private static final String FORMAT_TWO_STRINGS = "%s：%s%n";
    private static final String FORMAT_STRING_INT = "%s：%d%n";

    private static final int INITIAL_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;
    private static final int CONCURRENCY_LEVEL = 8;
    private static final int WRITE_THREAD_COUNT = 4;
    private static final int KEYS_PER_THREAD = 1_000;
    private static final int COMPUTE_THREAD_COUNT = 4;
    private static final int INCREMENTS_PER_THREAD = 10_000;
    private static final int FIRST_KEY_INDEX = 0;
    private static final int FIRST_THREAD_INDEX = 0;
    private static final int ZERO_COUNT = 0;
    private static final int COUNT_STEP = 1;

    private ConcurrentHashMapDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        demoConcurrentWrites();
        demoNullRejection();
        demoConcurrencyLevel();
        demoCompoundOperations();
    }

    /** 多写线程各写一批互不重叠的 key，验证并发写入不丢数据。 */
    private static void demoConcurrentWrites() throws InterruptedException {
        printSection(SECTION_CONCURRENT_WRITE);
        ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
        Thread[] writers = new Thread[WRITE_THREAD_COUNT];
        for (int i = FIRST_THREAD_INDEX; i < WRITE_THREAD_COUNT; i++) {
            final int threadIndex = i;
            writers[i] = new Thread(() -> {
                for (int j = FIRST_KEY_INDEX; j < KEYS_PER_THREAD; j++) {
                    map.put(KEY_PREFIX + threadIndex + KEY_SEPARATOR + j, j);
                }
            }, WRITER_THREAD_NAME_PREFIX + i);
            writers[i].start();
        }
        for (Thread writer : writers) {
            writer.join();
        }
        printInt(LABEL_FINAL_SIZE, map.size());
        printInt(LABEL_EXPECTED_SIZE, WRITE_THREAD_COUNT * KEYS_PER_THREAD);
    }

    /** null key 与 null value 都会被立即拒绝，避免「不存在」与「值为 null」语义混淆。 */
    private static void demoNullRejection() {
        printSection(SECTION_NULL);
        ConcurrentHashMap<String, String> map = new ConcurrentHashMap<>();
        try {
            map.put(null, VALUE_JAVA);
        } catch (NullPointerException e) {
            printString(LABEL_NULL_KEY, e.getClass().getSimpleName());
        }
        try {
            map.put(KEY_LANGUAGE, null);
        } catch (NullPointerException e) {
            printString(LABEL_NULL_VALUE, e.getClass().getSimpleName());
        }
    }

    /** JDK 8+ 的 concurrencyLevel 不再决定锁的段数，只作为初始容量的提示。 */
    private static void demoConcurrencyLevel() {
        printSection(SECTION_CONCURRENCY_LEVEL);
        ConcurrentHashMap<String, String> map =
                new ConcurrentHashMap<>(INITIAL_CAPACITY, LOAD_FACTOR, CONCURRENCY_LEVEL);
        printInt(LABEL_CONCURRENCY_LEVEL, CONCURRENCY_LEVEL);
        map.put(KEY_LANGUAGE, VALUE_JAVA);
    }

    /** 对比 putIfAbsent 的原子占位与 compute 的原子累加，并展示非原子 get+put 的丢失更新。 */
    private static void demoCompoundOperations() throws InterruptedException {
        printSection(SECTION_COMPOUND);
        ConcurrentHashMap<String, String> holder = new ConcurrentHashMap<>();
        printString(LABEL_PUT_IF_ABSENT_FIRST, String.valueOf(holder.putIfAbsent(KEY_LANGUAGE, VALUE_JAVA)));
        printString(LABEL_PUT_IF_ABSENT_SECOND, String.valueOf(holder.putIfAbsent(KEY_LANGUAGE, VALUE_RUST)));

        ConcurrentHashMap<String, Integer> atomicMap = new ConcurrentHashMap<>();
        ConcurrentHashMap<String, Integer> racyMap = new ConcurrentHashMap<>();
        Thread[] computers = new Thread[COMPUTE_THREAD_COUNT];
        for (int i = FIRST_THREAD_INDEX; i < COMPUTE_THREAD_COUNT; i++) {
            final int threadIndex = i;
            computers[i] = new Thread(() -> {
                for (int j = FIRST_KEY_INDEX; j < INCREMENTS_PER_THREAD; j++) {
                    atomicMap.compute(KEY_COUNTER,
                            (key, oldValue) -> (oldValue == null ? ZERO_COUNT : oldValue) + COUNT_STEP);
                    Integer oldValue = racyMap.get(KEY_COUNTER);
                    racyMap.put(KEY_COUNTER, (oldValue == null ? ZERO_COUNT : oldValue) + COUNT_STEP);
                }
            }, COMPUTE_THREAD_NAME_PREFIX + threadIndex);
            computers[i].start();
        }
        for (Thread computer : computers) {
            computer.join();
        }
        printInt(LABEL_ATOMIC_COUNTER, atomicMap.get(KEY_COUNTER));
        printInt(LABEL_RACY_COUNTER, racyMap.get(KEY_COUNTER));
        printInt(LABEL_EXPECTED_COUNTER, COMPUTE_THREAD_COUNT * INCREMENTS_PER_THREAD);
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
