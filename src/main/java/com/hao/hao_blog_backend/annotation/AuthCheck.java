package com.hao.hao_blog_backend.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/**
 * @Target 注解使用的位置
 * @Retention 注解保留在哪个时间段
 */
@Target(ElementType.METHOD) //作用在方法
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthCheck {
    //必须的权限
    String mustRole() default "";
}
