package com.hmg.notification.base.common.dto.sms.enumerate;

import lombok.Getter;

@Getter
public enum SmsTargetPropertyType {
  TARGET_A("target_a"),
  TARGET_B("target_b");

  private final String databaseName;

  SmsTargetPropertyType(String databaseName) {
    this.databaseName = databaseName;
  }

}
