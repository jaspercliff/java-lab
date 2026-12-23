package com.jasper.basic.annotation.repeatable;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
class TaggedService {
    @TrackTag("important")
    @TrackTag("billing")
    public void execute() {
        System.out.println("execute");
    }
}
