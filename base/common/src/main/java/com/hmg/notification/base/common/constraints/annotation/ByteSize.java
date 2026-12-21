package com.hmg.notification.base.common.constraints.annotation;

import com.hmg.notification.base.common.constraints.engine.ByteSizeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({
    ElementType.FIELD,
    ElementType.METHOD,
    ElementType.PARAMETER,
    ElementType.CONSTRUCTOR,
    ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = ByteSizeValidator.class)
public @interface ByteSize {

  int value();

  String message() default " must be less than ";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
