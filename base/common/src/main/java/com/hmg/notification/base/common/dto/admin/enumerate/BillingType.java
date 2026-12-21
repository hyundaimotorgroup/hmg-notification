package com.hmg.notification.base.common.dto.admin.enumerate;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum BillingType {
  SMS("SMS", 82, 1, 69),
  SMS_US("SMS-US", 1, 1, 1),
  SMS_MX("SMS-MX", 52, 52, 52),
  SMS_BR("SMS-BR", 55, 55, 55),
  SMS_JP("SMS-JP", 81, 81, 81),
  MMS("MMS", 82, 1, 69),
  LMS("LMS", 82, 1, 69),
  COUNT("COUNT", null, null, null),
  CONTENT_SIZE("CONTENT-SIZE", null, null, null),

  ALIMTALK("ALIMTALK", null, null, null),

  UNKNOWN("UNKNOWN", null, null, null),;
  ;

  private final String value;
  private final Integer krCountryCode;
  private final Integer naCountryCode;
  private final Integer euCountryCode;

  public String value() {
    return value;
  }

  public Integer defaultCountryCode(final ApplicationRegion region) {
    return switch(region) {
      case KR -> krCountryCode;
      case NA -> naCountryCode;
      case EU -> euCountryCode;
      default -> null;
    };
  }
}
