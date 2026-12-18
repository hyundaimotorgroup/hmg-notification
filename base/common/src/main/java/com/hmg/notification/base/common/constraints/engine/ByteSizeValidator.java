package com.hmg.notification.base.common.constraints.engine;

import com.hmg.notification.base.common.constraints.annotation.ByteSize;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

public class ByteSizeValidator implements ConstraintValidator<ByteSize, String> {

  private int max;

  public void initialize(ByteSize constraintAnnotation) {
    this.max = constraintAnnotation.value();
  }

  public boolean isValid(String object, ConstraintValidatorContext constraintContext) {
    return object == null || object.getBytes(StandardCharsets.UTF_8).length <= this.max;
  }
}
