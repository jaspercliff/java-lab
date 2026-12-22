package com.jasper.concurrency.threadBasic;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

/**
 * <b>进程（Process）</b>：程序的一次执行，是操作系统进行资源分配的基本单位，拥有独立的地址空间。
 *
 * <p><b>线程（Thread）</b>：进程中的一个执行单元，是 CPU 调度的基本单位，一个进程可以包含多个线程。
 *
 * <p>核心区别：
 *
 * <ul>
 *   <li>一个进程至少有一个线程（主线程），线程不能脱离进程独立存在。
 *   <li>同一进程的线程共享堆、方法区、文件句柄等资源；每个线程独占程序计数器、虚拟机栈、本地方法栈。
 *   <li>线程切换只切换执行上下文，开销通常小于进程切换，因此多线程并发能提升吞吐量。
 * </ul>
 *
 * @author jasper
 * @since 2026-11-28
 */
public final class ProcessAndThreadDemo {

    private ProcessAndThreadDemo() {}

    public static void main(String[] args) throws InterruptedException, IOException {
        printProcessInfo();

        Thread mainThread = Thread.currentThread();
        System.out.printf("主线程：名称=%s，线程 ID=%d%n", mainThread.getName(), mainThread.threadId());

        Thread childThread = new Thread(ProcessAndThreadDemo::printChildThreadInfo, "process-demo-worker");

        childThread.start();

        // 创建一个os级别的子进程
        new ProcessBuilder("sleep", "30").start();
        ProcessHandle.current()
                .children()
                .forEach(child -> {
                    System.out.println("子进程 PID：" + child.pid());
                });
        // join 保证子线程执行完成，避免 main 提前结束
        childThread.join();
    }

    /** 读取并打印当前 JVM 进程层面的信息。 */
    private static void printProcessInfo() {
        // JVM 管理工厂，提供获取 JVM 各种管理对象的静态方法 RuntimeMXBean MemoryMXBean ...
        // JVM 运行时信息
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();

        System.out.println("-".repeat(60));
        System.out.println("进程与线程信息");
        System.out.println("-".repeat(60));

        System.out.printf("当前 JVM 进程名：%s%n", runtimeBean.getName());
        // Java 9 引入的一个 API，主要用于获取和管理操作系统进程 关注操作系统层面的进程
        System.out.printf("当前进程 PID：%d%n", ProcessHandle.current().pid());
        System.out.printf("JVM 启动时间：%d ms%n", runtimeBean.getStartTime());
        System.out.printf("当前 JVM 活跃线程数：%d%n", Thread.activeCount());
    }

    /** 子线程任务：展示线程拥有独立的名称与 ID。 */
    private static void printChildThreadInfo() {
        Thread current = Thread.currentThread();

        System.out.printf("子线程正在运行，线程名=%s，线程 ID=%d%n", current.getName(), current.threadId());
    }
}
