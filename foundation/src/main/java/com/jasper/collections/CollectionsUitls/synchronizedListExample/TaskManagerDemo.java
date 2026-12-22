package com.jasper.collections.CollectionsUitls.synchronizedListExample;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author jasper
 * @since 2026-12-22 18:30:53 <br>
 */
public class TaskManagerDemo {
    public static void main(String[] args) throws InterruptedException {
        TaskManager manager = new TaskManager();
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 1000; i++) {
            int taskId = i;
            executor.submit(() -> manager.addTask("task-" + taskId));
        }
        Thread.sleep(2000);
        System.out.println(manager.size());

        executor.shutdown();
    }
}
