package com.jasper.collections.CollectionsUitls.synchronizedListExample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-22 <br>
 */
public class TaskManager {

    private final List<String> tasks = Collections.synchronizedList(new ArrayList<>());

    // private final List<String> tasks = new ArrayList<>();

    public void addTask(String task) {
        tasks.add(task);
    }

    public String getTask(int index) {
        return tasks.get(index);
    }

    public int size() {
        return tasks.size();
    }
}
