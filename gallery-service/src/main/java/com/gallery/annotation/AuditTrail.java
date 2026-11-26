package com.gallery.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *  аудит дій користувача. Після кожного виклику позначеного методу в журнал
 * аудиту потрапляє запис: хто, яка дія, який метод, успіх чи помилка (і яка).
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditTrail {

    String value();
}
