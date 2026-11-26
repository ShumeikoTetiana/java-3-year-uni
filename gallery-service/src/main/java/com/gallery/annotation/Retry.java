package com.gallery.annotation;

import org.springframework.dao.TransientDataAccessException;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * повтор виклику при тимчасових збоях (наприклад, обрив з'єднання з БД,
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Retry {

    int maxAttempts() default 3;

    Class<? extends Throwable>[] retryFor() default {TransientDataAccessException.class};

    long delayMillis() default 0;
}
