package com.hmg.notification.base.common.dto.sms.enumerate;

import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import io.micrometer.common.util.StringUtils;
import org.apache.commons.lang3.EnumUtils;

public enum SmsType {
  SMS,
  MMS,
  LMS,
  RELATIVE;

  public static SmsType fromString(String value) {
    if (StringUtils.isBlank(value))
      return null;

    var result = EnumUtils.getEnumIgnoreCase(SmsType.class, value);
    if (result == null)
      throw SmsException.of(value + " can't support as SMS type", ErrorType.SMS_RECORDS_SMS_TYPE_PARAMETER_INVALID_ERROR);

    return result;
  }
}
