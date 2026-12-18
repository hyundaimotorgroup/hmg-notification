package com.hmg.notification.base.common.dto.push.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PlatformType {
  IOS("APNS"),
  IOS_SANDBOX("APNS_SANDBOX"),
  ANDROID("GCM");

  private final String arnKeyword;
}
