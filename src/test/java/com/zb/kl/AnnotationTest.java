package com.zb.kl;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.AnnotationUtils;

@MyAnnotation2("222222")
public class AnnotationTest {

    public static void main(String[] args) {
        new AnnotationTest().test();
    }

    public void test() {
//        MyAnnotation annotation = AnnotationUtils.findAnnotation(AnnotationTest.class, MyAnnotation.class);
        MyAnnotation annotation = AnnotatedElementUtils.getMergedAnnotation(AnnotationTest.class, MyAnnotation.class);

        if (annotation != null) {
            System.out.println(annotation);

            System.out.println("name:" + AnnotationUtils.getValue(annotation, "name"));
            System.out.println("name:" + annotation.name());
            System.out.println("value:" + annotation.value());
        } else {
            System.out.println("无");
        }

        MyAnnotation2 annotation2 = AnnotatedElementUtils.getMergedAnnotation(AnnotationTest.class, MyAnnotation2.class);

        if (annotation2 != null) {
            System.out.println(annotation2);

            System.out.println("name:" + AnnotationUtils.getValue(annotation2, "name"));
            System.out.println("name:" + annotation2.name());
            System.out.println("value:" + annotation2.value());
        } else {
            System.out.println("无");
        }
    }
}

