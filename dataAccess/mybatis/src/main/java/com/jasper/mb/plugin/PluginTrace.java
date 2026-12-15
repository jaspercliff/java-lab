package com.jasper.mb.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 知识点：多插件执行顺序的可观测日志。
 *
 * <p>MyBatis 按 {@code <plugins>} 配置顺序依次调用
 * {@code interceptorChain.pluginAll(target)}：先配置的插件先被 wrap，后配置的插件
 * 包在<strong>更外层</strong>。因此一次调用里「前置逻辑」是后配置的先执行、
 * 「后置逻辑」是先配置的先执行（洋葱模型）。本类把各插件的 before/after 事件
 * 串起来，供 PluginTest 断言顺序。</p>
 */
public final class PluginTrace {

    private static final List<String> EVENTS = Collections.synchronizedList(new ArrayList<>());

    private PluginTrace() {
    }

    public static void add(String event) {
        EVENTS.add(event);
    }

    public static List<String> snapshot() {
        synchronized (EVENTS) {
            return new ArrayList<>(EVENTS);
        }
    }

    public static void reset() {
        EVENTS.clear();
    }
}
