package jasper.thread.cooperation;

import java.util.concurrent.Exchanger;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 【第五阶段 · 线程协作与并发工具】Exchanger 两线程数据交换。
 *
 * <p>{@link Exchanger} 提供一个<b>同步点</b>：两个线程各自调用 {@code exchange(V)} 交出数据，
 * 当第二个线程也到达时，两者的数据互换并各自返回。它只能用于<b>成对</b>线程，但对象可以反复使用。
 *
 * <p>典型场景：遗传算法交换染色体、流水线中两个 worker 交换中间产物、双缓冲区的填充与消费角色互换。
 *
 * <p>本例让两个线程连续交换 3 轮数据，展示「可重复配对」；使用带超时的 {@code exchange(data, timeout, unit)}
 * 防止另一方缺席时永久等待。
 *
 * @author jasper
 * @since 2026-11-28 <br>
 */
public final class ExchangerDemo {

    private static final int SEPARATOR_LENGTH = 60;
    private static final String SEPARATOR = "-".repeat(SEPARATOR_LENGTH);
    private static final String TITLE = "Exchanger 两线程数据交换";

    private static final int EXCHANGE_ROUNDS = 3;
    private static final int FIRST_ROUND = 1;
    private static final long ROUND_SLEEP_MILLIS = 20L;
    private static final long EXCHANGE_TIMEOUT_SECONDS = 2L;
    private static final long JOIN_TIMEOUT_MILLIS = 5_000L;

    private static final String THREAD_A_NAME = "worker-A";
    private static final String THREAD_B_NAME = "worker-B";
    private static final String DATA_PREFIX_A = "A-round-";
    private static final String DATA_PREFIX_B = "B-round-";

    private static final String FORMAT_EXCHANGE = "%s：第 %d 轮，交出=%s，收到=%s%n";
    private static final String FORMAT_EXIT = "%s：交换结束%n";
    private static final String FORMAT_ERROR = "%s：交换失败（%s），退出%n";

    private ExchangerDemo() {
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println(SEPARATOR);
        System.out.println(TITLE);
        System.out.println(SEPARATOR);

        Exchanger<String> exchanger = new Exchanger<>();
        Thread workerA = new Thread(() -> exchange(exchanger, THREAD_A_NAME, DATA_PREFIX_A), THREAD_A_NAME);
        Thread workerB = new Thread(() -> exchange(exchanger, THREAD_B_NAME, DATA_PREFIX_B), THREAD_B_NAME);
        workerA.start();
        workerB.start();
        workerA.join(JOIN_TIMEOUT_MILLIS);
        workerB.join(JOIN_TIMEOUT_MILLIS);
    }

    /** 与搭档线程进行多轮交换，每轮交出自己的数据、拿到对方的数据。 */
    private static void exchange(Exchanger<String> exchanger, String name, String dataPrefix) {
        try {
            for (int round = FIRST_ROUND; round <= EXCHANGE_ROUNDS; round++) {
                String outgoing = dataPrefix + round;
                String incoming = exchanger.exchange(outgoing, EXCHANGE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                System.out.printf(FORMAT_EXCHANGE, name, round, outgoing, incoming);
                Thread.sleep(ROUND_SLEEP_MILLIS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf(FORMAT_ERROR, name, e.getClass().getSimpleName());
        } catch (TimeoutException e) {
            System.out.printf(FORMAT_ERROR, name, e.getClass().getSimpleName());
        }
        System.out.printf(FORMAT_EXIT, name);
    }
}
