package com.jasper.creational.propotype;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.ToString;

/**
 * @author jasper
 * @since 2026-12-02 <br>
 */
@Getter
@ToString
public class CloneableMailTemplate implements Cloneable {

    private String subject;
    private List<String> receivers;

    public CloneableMailTemplate(final String subject, final List<String> receivers) {
        this.subject = subject;
        this.receivers = new ArrayList<>(receivers);
    }

    public void setSubject(final String subject) {
        this.subject = subject;
    }

    /** 浅拷贝：String 不可变可共享，但 receivers 与原型指向同一个 List */
    @Override
    protected CloneableMailTemplate clone() throws CloneNotSupportedException {
        return (CloneableMailTemplate) super.clone();
    }

    public CloneableMailTemplate deepCopy() throws CloneNotSupportedException {
        final CloneableMailTemplate copy = (CloneableMailTemplate) super.clone();
        copy.receivers = new ArrayList<>(this.receivers);
        return copy;
    }
}
