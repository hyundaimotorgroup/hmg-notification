package com.hmg.notification.base.common.utils;

import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Email;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

public final class EmailUtils {

  private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
  private static final Validator VALIDATOR = FACTORY.getValidator();

  private EmailUtils() {
  }

  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  private static final class EmailHolder {
    @Email
    private final String email;
  }

  public static String parseDomain(final String fromEmail) {
    if (!fromEmail.contains("@")) {
      return fromEmail;
    }

    return StringUtils.substringAfterLast(fromEmail, "@");
  }

  public static void validateEmail(final String email) {
    var violations = VALIDATOR.validate(new EmailHolder(email));
    if (!violations.isEmpty())
      throw CommonNotificationException.of(ErrorType.INVALID_EMAIL_FORMAT_ERROR);
    }
  }

