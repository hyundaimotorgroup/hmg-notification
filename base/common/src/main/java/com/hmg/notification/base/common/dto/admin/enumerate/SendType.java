package com.hmg.notification.base.common.dto.admin.enumerate;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

@Getter
public enum SendType {
  SINGLE,
  MULTIPLE,
  BULK,
  PIPELINE,
  UNKNOWN;

  public static SendType of(String sendType) {
    for (var value : SendType.values()) {
      if (StringUtils.equalsIgnoreCase(sendType, value.name())) {
        return value;
      }
    }
    throw new IllegalArgumentException("No such send type; " + sendType);
  }
}
