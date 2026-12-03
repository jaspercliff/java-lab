package com.jasper.creational.propotype;

import java.util.ArrayList;
import java.util.List;

/**
 * @author jasper
 * @since 2026-12-02 <br>
 */
public final class PrototypeDemo {

    private PrototypeDemo() {}

    public static void main(final String[] args) throws CloneNotSupportedException {
        final MailTemplateRegistry registry = new MailTemplateRegistry();

        // 从原型复制两个副本，改其中一个
        final MailTemplate first = registry.create("welcome");
        final MailTemplate second = registry.create("welcome");
        first.setSubject("欢迎张三");
        first.addReceiver("zhangsan@example.com");

        System.out.println(first);
        System.out.println(second);
        // 再从注册表取一次，原型未被污染
        System.out.println(registry.create("welcome"));

        // 对比：Cloneable 默认浅拷贝，改副本的 receivers 会污染原型
        final CloneableMailTemplate prototype =
                new CloneableMailTemplate("欢迎使用", new ArrayList<>(List.of("user@example.com")));
        final CloneableMailTemplate shallowCopy = prototype.clone();
        shallowCopy.getReceivers().add("hacker@example.com");
        System.out.println(prototype.getReceivers());
        // 用 deepCopy() 则互不影响
        final CloneableMailTemplate deepCopy = prototype.deepCopy();
        deepCopy.getReceivers().add("other@example.com");
        System.out.println(prototype.getReceivers());
        System.out.println(deepCopy);
    }
}
