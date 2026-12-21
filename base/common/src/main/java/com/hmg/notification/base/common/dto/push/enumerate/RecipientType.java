package com.hmg.notification.base.common.dto.push.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PushException;
import java.util.Arrays;
import org.apache.commons.lang3.StringUtils;

public enum RecipientType {
  DEVICE,ALIAS;

  public static RecipientType of(String type) {
    return Arrays.stream(RecipientType.values())
        .filter(value -> StringUtils.equalsIgnoreCase(value.name(), type))
        .findFirst()
        .orElseThrow(() -> PushException.of("Bulk push insert value error :" + type,
            ErrorType.PUSH_DEVICE_TYPE_ERROR));
  }
}
