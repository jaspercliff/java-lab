package com.jasper.creational.propotype;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import lombok.ToString;

/**
 * @author jasper
 * @since 2026-12-02 <br>
 */
@ToString
public final class MailTemplate {

    private String subject;
    private final List<String> receivers;

    public MailTemplate(final String subject, final List<String> receivers) {
        this.subject = subject;
        this.receivers = new ArrayList<>(receivers);
    }

    // 拷贝构造：引用字段重新创建，深拷贝
    private MailTemplate(final MailTemplate source) {
        this(source.subject, source.receivers);
    }

    public MailTemplate copy() {
        return new MailTemplate(this);
    }

    public void setSubject(final String subject) {
        this.subject = subject;
    }

    public void addReceiver(final String receiver) {
        receivers.add(receiver);
    }

    public List<String> getReceivers() {
        return Collections.unmodifiableList(receivers);
    }
}
