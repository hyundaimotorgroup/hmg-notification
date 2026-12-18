package com.hmg.notification.base.common.constraints.engine;

import com.hmg.notification.base.common.constraints.annotation.ConditionalNotBlank;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.PropertyAccessorFactory;

public class ConditionalValidation implements ConstraintValidator<ConditionalNotBlank, Object> {

  private String conditionalField;
  private List<String> conditionalValues;
  private String notBlankRequiredField;
  private String message;

  @Override
  public void initialize(ConditionalNotBlank constraintAnnotation) {
    ConstraintValidator.super.initialize(constraintAnnotation);
    this.conditionalField = constraintAnnotation.conditionalField();
    this.conditionalValues = Arrays.asList(constraintAnnotation.conditionalValues());
    this.notBlankRequiredField = constraintAnnotation.notBlankRequiredField();
    this.message = constraintAnnotation.message();
  }

  @Override
  public boolean isValid(Object object, ConstraintValidatorContext context) {
    Object actualConditionalValue = PropertyAccessorFactory
        .forDirectFieldAccess(object)
        .getPropertyValue(conditionalField);
    if (actualConditionalValue == null) {
      return true;
    }
    if (!conditionalValues.contains((String) actualConditionalValue)) {
      return true;
    }
    Object requiredValue = PropertyAccessorFactory
        .forDirectFieldAccess(object)
        .getPropertyValue(notBlankRequiredField);
    if (StringUtils.isNotBlank((String) requiredValue)) {
      return true;
    }
    context.disableDefaultConstraintViolation();
    context.buildConstraintViolationWithTemplate(message)
        .addPropertyNode(notBlankRequiredField)
        .addConstraintViolation();
    return false;
  }
}