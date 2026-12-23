package com.jasper.basic.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.CONSTRUCTOR, ElementType.METHOD})
@interface Tag {
    String value();
}

@Tag("service")
class TaggedService {
    @Tag("name")
    private String name = "demo";

    @Tag("constructor")
    public TaggedService() {}

    @Tag("execute")
    public void execute() {}
}

public class AllElementAnnotationDemo {
    public static void main(String[] args) throws Exception {
        Class<TaggedService> type = TaggedService.class;
        System.out.println(type.getAnnotation(Tag.class).value());

        Field field = type.getDeclaredField("name");
        System.out.println(field.getAnnotation(Tag.class).value());

        Constructor<TaggedService> constructor = type.getDeclaredConstructor();
        System.out.println(constructor.getAnnotation(Tag.class).value());

        Method method = type.getDeclaredMethod("execute");
        System.out.println(method.getAnnotation(Tag.class).value());
    }
}
