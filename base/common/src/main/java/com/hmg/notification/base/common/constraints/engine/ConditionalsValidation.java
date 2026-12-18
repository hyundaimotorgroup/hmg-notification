package com.hmg.notification.base.common.constraints.engine;

import com.hmg.notification.base.common.constraints.annotation.ConditionalNotBlanks;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.HashSet;
import java.util.Set;

public class ConditionalsValidation implements ConstraintValidator<ConditionalNotBlanks, Object> {

  private Set<ConditionalValidation> validations;

  @Override
  public void initialize(final ConditionalNotBlanks constraintAnnotations) {
    ConstraintValidator.super.initialize(constraintAnnotations);
    validations = new HashSet<>();
    for (var constraintAnnotation : constraintAnnotations.value()) {
      final var validation = new ConditionalValidation();
      validation.initialize(constraintAnnotation);
      validations.add(validation);
    }
  }

  @Override
  public boolean isValid(Object object, ConstraintValidatorContext context) {
    for (var validation : validations) {
      final var isValid = validation.isValid(object, context);
      if (!isValid) {
        return false;
      }
    }

    return true;
  }
}