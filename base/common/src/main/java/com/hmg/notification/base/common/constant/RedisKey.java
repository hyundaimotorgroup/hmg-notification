package com.hmg.notification.base.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RedisKey {
  PHONE_VERIFICATION_KEY("phone-verification:{%s}:%s"),                                   // phone-verification:{PRODUCT_ID}:PHONE_NUMBER
  PHONE_VERIFICATION_DAILY_TRY_COUNT_KEY("phone-verification-daily-try-count:{%s}:%s"),   // phone-verification-daily-try-count:{PRODUCT_ID}:PHONE_NUMBER
  PHONE_VERIFICATION_RETRY_COUNT_KEY("phone-verification-retry-count:{%s}:%s");           // phone-verification-retry-count:{PRODUCT_ID}:PHONE_NUMBER

  private final String value;
}