package com.jasper.creational.singleton.supplier;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * @author jasper
 * @since 2026-12-01 <br>
 *     封装通用 DCL 工具类
 */
public final class SingletonHolder<T> {

    private volatile T instance;

    private final Supplier<? extends T> supplier;

    public SingletonHolder(Supplier<? extends T> supplier) {
        this.supplier = Objects.requireNonNull(supplier);
    }

    public T get() {
        if (instance == null) {
            synchronized (this) {
                if (instance == null) {
                    instance = Objects.requireNonNull(supplier.get());
                }
            }
        }

        return instance;
    }
}
