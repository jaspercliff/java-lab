package com.jasper.basic.annotation;

import java.lang.reflect.Method;

/**
 * @author jasper
 * @since 2026-12-23 <br>
 */
class AnnotatedService {
    @ReadAnnotation("Hello, Annotation!")
    public void myMethod() {}
}

public class AnnotatedElementDemo {
    public static void main(String[] args) throws Exception {
        Method method = AnnotatedService.class.getMethod("myMethod");

        if (method.isAnnotationPresent(ReadAnnotation.class)) {
            ReadAnnotation annotation = method.getAnnotation(ReadAnnotation.class);
            System.out.println(annotation.value()); // Hello, Annotation!
        }
    }
}
