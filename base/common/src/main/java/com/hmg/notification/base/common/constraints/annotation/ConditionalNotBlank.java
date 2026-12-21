package com.hmg.notification.base.common.constraints.annotation;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import com.hmg.notification.base.common.constraints.engine.ConditionalValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Target(TYPE)
@Retention(RUNTIME)
@Constraint(validatedBy = ConditionalValidation.class)
public @interface ConditionalNotBlank {

  String message() default "{invalid.conditional.field}";

  Class<?>[] groups() default {};

  String conditionalField();

  String[] conditionalValues();

  String notBlankRequiredField();

  Class<? extends Payload>[] payload() default {};
}