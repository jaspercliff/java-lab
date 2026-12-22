package jasper.thread.jmm;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 【第三阶段 · JMM】对象的安全发布（Safe Publication）。
 *
 * <p><b>发布（Publish）</b>是指让对象引用对多个线程可见；<b>安全发布</b>则保证其他线程不仅看到引用，
 * 还能看到对象<b>完整初始化后的状态</b>。若只是把引用写入普通共享变量（不安全发布），
 * 读者可能看到「引用非 null 但字段仍是默认值」的半构造对象。
 *
 * <p>JMM 提供的安全发布手段：
 * <ul>
 *     <li>在<b>静态初始化器</b>中初始化对象引用（JVM 保证类初始化线程安全）。</li>
 *     <li>把引用声明为 <b>volatile</b>，或用 <b>AtomicReference</b> 保存。</li>
 *     <li>把引用存入 <b>final 域</b>，或在<b>正确构造</b>的对象中使用 final 域（不可变对象）。</li>
 *     <li>在 <b>synchronized</b> 同步块内发布，读者也在同一把锁的同步块内读取。</li>
 *     <li>把引用放入 <b>线程安全容器</b>（如 ConcurrentHashMap），借助容器的 happens-before 保证。</li>
 * </ul>
 * <p>本例逐一演示上述安全发布方式，并与不安全发布做对照。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class SafePublicationDemo {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String TITLE = "对象的安全发布";
    private static final String SECTION_UNSAFE = "【一】不安全发布：普通引用，可能读到半构造对象";
    private static final String SECTION_VOLATILE = "【二】volatile 引用发布：可见性保证";
    private static final String SECTION_SYNCHRONIZED = "【三】synchronized 同步块发布：监视器锁保证";
    private static final String SECTION_FINAL = "【四】final 域 / 不可变对象发布：final 语义保证";
    private static final String SECTION_STATIC = "【五】静态初始化器发布：JVM 类初始化保证";
    private static final String SECTION_ENUM = "【六】枚举单例发布：天然安全";
    private static final String SECTION_CONTAINER = "【七】线程安全容器发布：ConcurrentHashMap 保证";
    private static final String LABEL_OBSERVED_VALUE = "读线程观察到的 value";
    private static final String LABEL_EXPECTED_VALUE = "期望的 value";
    private static final String CONCLUSION_UNSAFE = "结论：普通引用不保证初始化值可见，可能读到默认值 0。";
    private static final String CONCLUSION_SAFE = "结论：安全发布保证读者看到完整初始化的对象。";
    private static final String NOTE = "说明：除第一项外，其余发布方式均建立 happens-before，读者必见初始化值。";
    private static final String FORMAT_STRING_INT = "%s：%d%n";
    private static final String FORMAT_LABEL = "%s%n";

    private static final String THREAD_WRITER = "publish-writer";
    private static final String THREAD_READER = "publish-reader";
    private static final String KEY = "holder";

    private static final int ORIGIN = 0;
    private static final int ONE = 1;
    private static final int PUBLISHED_VALUE = 999;
    private static final long MAX_SPINS = 1_000_000L;
    private static final int MAX_ATTEMPTS = 1_000_000;
    private static final long TIMEOUT_SECONDS = 5L;
    private static final long MILLIS_PER_SECOND = 1_000L;

    /** 不安全发布用的普通引用。 */
    private static Holder plainHolder;

    /** volatile 引用发布。 */
    private static volatile Holder volatileHolder;

    /** synchronized 发布用的引用与锁。 */
    private static final Object PUBLISH_LOCK = new Object();
    private static Holder synchronizedHolder;

    /** final 域发布用的普通引用（对象本身是不可变的）。 */
    private static ImmutableHolder immutableHolder;

    /** 线程安全容器发布。 */
    private static final ConcurrentHashMap<String, Holder> CONTAINER = new ConcurrentHashMap<>();

    private SafePublicationDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        printHeader();
        demoUnsafePublication();
        demoVolatilePublication();
        demoSynchronizedPublication();
        demoFinalFieldPublication();
        demoStaticInitialization();
        demoEnumSingleton();
        demoContainerPublication();
    }

    /** 一：普通引用发布，读者可能看到 value 仍为默认值的半构造对象。 */
    private static void demoUnsafePublication() throws InterruptedException {
        System.out.println(SECTION_UNSAFE);
        plainHolder = null;
        publishAndRead(() -> plainHolder = new Holder(PUBLISHED_VALUE),
                () -> {
                    Holder observed = spinForRef(() -> plainHolder);
                    if (observed != null) {
                        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, observed.value);
                    }
                });
        System.out.println(CONCLUSION_UNSAFE);
    }

    /** 二：volatile 引用，写 volatile 刷回主内存，读 volatile 重新加载，初始化值必可见。 */
    private static void demoVolatilePublication() throws InterruptedException {
        System.out.println(SECTION_VOLATILE);
        volatileHolder = null;
        publishAndRead(() -> volatileHolder = new Holder(PUBLISHED_VALUE),
                () -> {
                    Holder observed = spinForRef(() -> volatileHolder);
                    if (observed != null) {
                        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, observed.value);
                    }
                });
        System.out.println(CONCLUSION_SAFE);
    }

    /** 三：同一把锁下发布与读取，unlock hb 后续 lock，初始化值必可见。 */
    private static void demoSynchronizedPublication() throws InterruptedException {
        System.out.println(SECTION_SYNCHRONIZED);
        synchronizedHolder = null;
        publishAndRead(() -> {
            synchronized (PUBLISH_LOCK) {
                synchronizedHolder = new Holder(PUBLISHED_VALUE);
            }
        }, () -> {
            int attempts = ORIGIN;
            while (attempts < MAX_ATTEMPTS) {
                synchronized (PUBLISH_LOCK) {
                    if (synchronizedHolder != null) {
                        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, synchronizedHolder.value);
                        return;
                    }
                }
                attempts++;
                Thread.yield();
            }
        });
        System.out.println(CONCLUSION_SAFE);
    }

    /** 四：不可变对象（final 域），只要正确构造，即使普通引用发布也保证初始化值可见。 */
    private static void demoFinalFieldPublication() throws InterruptedException {
        System.out.println(SECTION_FINAL);
        immutableHolder = null;
        publishAndRead(() -> immutableHolder = new ImmutableHolder(PUBLISHED_VALUE),
                () -> {
                    ImmutableHolder observed = spinForRef(() -> immutableHolder);
                    if (observed != null) {
                        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, observed.value);
                    }
                });
        System.out.println(CONCLUSION_SAFE);
    }

    /** 五：静态初始化器由 JVM 保证线程安全，类初始化完成时字段已就绪。 */
    private static void demoStaticInitialization() {
        System.out.println(SECTION_STATIC);
        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, StaticInitHolder.INSTANCE.value);
        System.out.println(CONCLUSION_SAFE);
    }

    /** 六：枚举单例由 JVM 保证只初始化一次且线程安全。 */
    private static void demoEnumSingleton() {
        System.out.println(SECTION_ENUM);
        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, SingletonEnum.INSTANCE.value());
        System.out.println(CONCLUSION_SAFE);
    }

    /** 七：ConcurrentHashMap 的 put 与 get 建立 happens-before，value 被安全发布。 */
    private static void demoContainerPublication() throws InterruptedException {
        System.out.println(SECTION_CONTAINER);
        CONTAINER.clear();
        publishAndRead(() -> CONTAINER.put(KEY, new Holder(PUBLISHED_VALUE)),
                () -> {
                    Holder observed = spinForRef(() -> CONTAINER.get(KEY));
                    if (observed != null) {
                        System.out.printf(FORMAT_STRING_INT, LABEL_OBSERVED_VALUE, observed.value);
                    }
                });
        System.out.println(CONCLUSION_SAFE);
    }

    /** 启动写线程与读线程，等待二者结束后打印期望值。 */
    private static void publishAndRead(Runnable publisher, Runnable readerTask) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(ONE);
        Thread writer = new Thread(() -> {
            publisher.run();
            latch.countDown();
        }, THREAD_WRITER);
        Thread reader = new Thread(readerTask, THREAD_READER);

        reader.start();
        writer.start();
        latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        reader.join(TIMEOUT_SECONDS * MILLIS_PER_SECOND);
        System.out.printf(FORMAT_STRING_INT, LABEL_EXPECTED_VALUE, PUBLISHED_VALUE);
    }

    /** 有界自旋等待引用变为非 null，避免死循环。 */
    private static <T> T spinForRef(Supplier<T> supplier) {
        T observed = supplier.get();
        long spins = ORIGIN;
        while (observed == null && spins < MAX_SPINS) {
            spins++;
            Thread.onSpinWait();
            observed = supplier.get();
        }
        return observed;
    }

    /** 打印标题栏。 */
    private static void printHeader() {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);
        System.out.printf(FORMAT_LABEL, NOTE);
    }

    /** 普通可变对象：字段非 final，作为不安全发布的观察对象。 */
    private static final class Holder {

        private int value;

        private Holder(int value) {
            this.value = value;
        }
    }

    /** 不可变对象：字段 final，正确构造后即为安全发布。 */
    private static final class ImmutableHolder {

        private final int value;

        private ImmutableHolder(int value) {
            this.value = value;
        }
    }

    /** 静态初始化器：JVM 保证类初始化过程的线程安全与可见性。 */
    private static final class StaticInitHolder {

        private static final Holder INSTANCE = new Holder(PUBLISHED_VALUE);
    }

    /** 枚举单例：由 JVM 保证唯一实例与线程安全。 */
    private enum SingletonEnum {

        INSTANCE;

        private final Holder holder = new Holder(PUBLISHED_VALUE);

        private int value() {
            return holder.value;
        }
    }
}
