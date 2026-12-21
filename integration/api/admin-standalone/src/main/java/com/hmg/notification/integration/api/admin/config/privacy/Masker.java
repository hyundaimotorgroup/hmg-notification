package com.hmg.notification.integration.api.admin.config.privacy;

import io.micrometer.common.util.StringUtils;

public final class Masker {

  private static final String koreanRegex = "^[\\uAC00-\\uD7A3]+$";

  public static String masking(MaskingType type, String value) {
    if (type == null)
      return value;

    if (StringUtils.isBlank(value))
      return value;

    return switch (type) {
      case NAME -> nameMasking(value);
      case PHONE_NUMBER -> phoneNumberMasking(value);
    };
  }

  private static String phoneNumberMasking(String value) {
    var sb = new StringBuilder();

    var count = 4;
    for (int i = value.length() - 1; i >= 0; i--) {
      if (count > 0 && value.charAt(i) != '-') {
        sb.append('*');
        count--;
      } else if (count == 0) {
        String str = value.substring(0, i+1);
        return str + sb.reverse();
      }
      else {
        sb.append(value.charAt(i));
      }
    }

    return sb.reverse().toString();
  }

  private static String nameMasking(String value) {
    if (value.length() == 1) {
      return "*";
    }
    if (value.length() == 2) {
      return value.charAt(0) + "*";
    }

    return value.charAt(0) + "*".repeat(value.length() - 2) + value.charAt(value.length() - 1);
  }

  private boolean isKorean(String str) {
    return str.matches(koreanRegex);
  }
}
