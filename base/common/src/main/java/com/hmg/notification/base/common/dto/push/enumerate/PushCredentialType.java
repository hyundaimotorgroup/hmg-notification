package com.hmg.notification.base.common.dto.push.enumerate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PushCredentialType {
  APNS("APNS"),
  FCM("GCM"); // AWS SNS uses "GCM" internally

  private final String name;
}
