package com.hmg.notification.base.common.utils;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

public class PhoneUtils {

  private static final String KR_LOCALE_CODE = "KR";
  private static final String KR_COUNTRY_CODE = "82";
  private static final String KR_INTERNATIONAL_COUNTRY_CODE = "+82";
  private static final String KR_PHONE_PREFIX = "01";
  private static final String INTERNATIONAL_PHONE_PREFIX = "+";
  private static final Pattern KR_OPT_OUT_NUMBER_PATTERN = Pattern.compile("080[0-9-]+");
  private static final PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();

  private PhoneUtils() {
  }

  public static Pair<Integer, String> formatToE164(final String phoneNumber) {
    if (StringUtils.isBlank(phoneNumber)) {
      throw CommonNotificationException.of(String.format(ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR.getMessage(), phoneNumber),
          ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR);
    }

    try {
      PhoneNumber phone;

      // Treat non-korean numbers as international number and prefix with '+'
      if (isKoreanNumber(phoneNumber)) {
        phone = phoneNumberUtil.parse(phoneNumber, KR_LOCALE_CODE);
      } else {
        final var internationalPhoneNumber = phoneNumber.startsWith(INTERNATIONAL_PHONE_PREFIX) ? phoneNumber : INTERNATIONAL_PHONE_PREFIX + phoneNumber;
        phone = phoneNumberUtil.parse(internationalPhoneNumber, null);
      }

      if (!phoneNumberUtil.isValidNumber(phone)) {
        throw CommonNotificationException.of(String.format(ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR.getMessage(), phoneNumber),
            ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR);
      }

      return Pair.of(
          phone.getCountryCode(), phoneNumberUtil.format(phone, PhoneNumberUtil.PhoneNumberFormat.E164)
      );

    } catch (NumberParseException e) {
      throw CommonNotificationException.of(String.format(ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR.getMessage(), phoneNumber),
          ErrorType.INVALID_RECEIVER_NUMBER_FORMAT_ERROR);
    }

  }

  public static boolean isKoreanNumber(String phoneNumber) {
    return phoneNumber.startsWith(KR_COUNTRY_CODE) || phoneNumber.startsWith(KR_INTERNATIONAL_COUNTRY_CODE) || phoneNumber.startsWith(KR_PHONE_PREFIX);
  }

  public static boolean checkIfKrOptOutNumber(String optOutNumber) {
    if (StringUtils.isBlank(optOutNumber)) {
      return false;
    }

    return KR_OPT_OUT_NUMBER_PATTERN.matcher(optOutNumber).matches();
  }
}
