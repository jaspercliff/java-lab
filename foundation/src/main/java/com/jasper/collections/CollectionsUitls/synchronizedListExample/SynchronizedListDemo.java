package com.jasper.collections.CollectionsUitls.synchronizedListExample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-22 18:20:06 <br>
 */
public class SynchronizedListDemo {
    public static void main(String[] args) {
        List<String> list = Collections.synchronizedList(new ArrayList<String>());

        /**
         * public void add(int index, E element) { synchronized (mutex) {list.add(index, element);} }
         *
         * <p>底层仍然是 ArrayList，只是通过包装器对方法加了同步锁。 可以保证 add()、remove()、get() 等单个方法调用的线程安全
         */
        list.add("Java");
        list.add("Spring");

        System.out.println(list);
    }
}
