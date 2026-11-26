package com.gallery.annotation;

import com.gallery.validation.PhotoAccessValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *  Bean Validation constraint (рівень класу).
 */
@Documented
@Constraint(validatedBy = PhotoAccessValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhotoAccess {

    String message() default "Photo access settings are invalid";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
