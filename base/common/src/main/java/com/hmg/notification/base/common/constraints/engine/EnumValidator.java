package com.hmg.notification.base.common.constraints.engine;

import com.hmg.notification.base.common.constraints.annotation.Enum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;

public class EnumValidator implements ConstraintValidator<Enum, String> {

  private Enum enumerate;

  @Override
  public void initialize(Enum constraintAnnotation) {
    this.enumerate = constraintAnnotation;
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (enumerate.setDefaultValue() && value == null) {
      return true;
    }
    var constants = enumerate.clazz().getEnumConstants();
    if (Objects.nonNull(constants)) {
      for (var constant : constants) {
        if (StringUtils.equalsIgnoreCase(value, constant.name())) {
          return true;
        }
      }
    }

    return false;
  }
}
