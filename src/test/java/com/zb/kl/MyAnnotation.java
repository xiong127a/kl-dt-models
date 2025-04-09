package com.zb.kl;

import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 * .
 *
 * @author qianyue
 * @since 2025-04-08
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Inherited
public @interface MyAnnotation {

    @AliasFor("name")
    String value() default "";

    @AliasFor("value")
    String name() default "";
}
