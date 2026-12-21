package com.hmg.notification.base.common.constraints.engine;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import org.apache.commons.lang3.StringUtils;

public class DateTimeValidator implements ConstraintValidator<DateTime, String> {

  @Override
  public void initialize(DateTime constraintAnnotation) {
    ConstraintValidator.super.initialize(constraintAnnotation);
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (StringUtils.isBlank(value)) {
      return true;
    }
    try {
      ZonedDateTime.parse(value);
    } catch (DateTimeParseException e) {
      return false;
    }

    return true;
  }
}
