package com.jasper.basic.annotation.repeatable;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
public class RepeatableReflectionDemo {
    public static void main(String[] args) throws Exception {
        Method method = TaggedService.class.getMethod("execute");
        TrackTag[] tags = method.getAnnotationsByType(TrackTag.class);
        System.out.println(Arrays.toString(tags));

        // 也可以直接读取容器注解
        TrackTags container = method.getAnnotation(TrackTags.class);
        System.out.println(container != null ? Arrays.toString(container.value()) : "无容器注解");
    }
}
