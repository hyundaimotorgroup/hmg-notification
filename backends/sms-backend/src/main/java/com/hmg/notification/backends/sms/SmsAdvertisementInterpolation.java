package com.hmg.notification.backends.sms;

import com.hmg.notification.base.common.dto.sms.constant.SmsAdvertisementConstants;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSetting;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

public class SmsAdvertisementInterpolation {

  public static boolean checkIfAbleToSend(final String countryCode) {
    if (StringUtils.isBlank(countryCode)) {
      return false;
    }

    if (countryCode.equals(SmsAdvertisementConstants.COUNTRY_CODE_KR)) {
      return checkIfAbleToSendKr();
    }

    return false;
  }

  private static boolean checkIfAbleToSendKr() {
    final var now = ZonedDateTime.now().withZoneSameInstant(ZoneId.of("Asia/Seoul")).toLocalTime();
    return SmsAdvertisementConstants.ADVERTISEMENT_KR_START_TIME.isBefore(now) &&
        SmsAdvertisementConstants.ADVERTISEMENT_KR_END_TIME.isAfter(now);
  }

  public static boolean validateParameters(
      final String countryCode,
      final Map<String, String> parameters) {
    if (StringUtils.isBlank(countryCode) || parameters == null || parameters.isEmpty()) {
      return false;
    }

    if (countryCode.equals(SmsAdvertisementConstants.COUNTRY_CODE_KR)) {
      return validateParametersKr(parameters);
    }

    return false;
  }

  private static boolean validateParametersKr(final Map<String, String> parameters) {
    return parameters.keySet().containsAll(SmsAdvertisementConstants.RESERVED_PARAMETERS_KR);
  }

  public static String interpolateBody(
      final SmsType type,
      final String countryCode,
      final String body,
      final SmsAdvertisementOptOutSetting optOutSetting) {
    if (type == null || StringUtils.isBlank(countryCode) || optOutSetting == null) {
      throw SmsException.of(
          "Cannot replace parameters for SMS advertisement",
          ErrorType.SMS_ADVERTISEMENT_PARAMETER_INVALID_ERROR);
    }

    // TODO: Need internationalization
    return interpolateBodyKr(type, body, optOutSetting);
  }

  public static String interpolateTitleKr(final String title) {
    return SmsAdvertisementConstants.ADVERTISEMENT_KR_PREFIX + title;
  }

  public static String interpolateBodyKr(
      final SmsType type,
      final String body,
      final SmsAdvertisementOptOutSetting optOutSetting) {
    return SmsAdvertisementConstants.ADVERTISEMENT_KR_CONTENT_PREFIX +
        (type == SmsType.SMS ? "\n" : "\n\n") +
        body +
        (type == SmsType.SMS ? "\n" : "\n\n") +
        SmsAdvertisementConstants.ADVERTISEMENT_KR_OPT_OUT_CONTENT_SUFFIX +
        optOutSetting.number();
  }

}
