package com.zb.kl;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

//@Inherited
@MyAnnotation
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface MyAnnotation2 {

    @AliasFor(annotation = MyAnnotation.class, attribute = "value")
    String value() default "";

    @AliasFor(annotation = MyAnnotation.class)
    String name() default "";

//    @AliasFor("value")
//    String code() default "";
}
