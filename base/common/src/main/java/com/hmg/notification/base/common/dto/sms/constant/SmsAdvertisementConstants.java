package com.hmg.notification.base.common.dto.sms.constant;

import java.time.LocalTime;
import java.util.Set;

public class SmsAdvertisementConstants {

  public static final String COUNTRY_CODE_KR = "82";
  public static final String PARAMETER_KR_SENDER_NAME = "@senderName";
  public static final String ADVERTISEMENT_KR_PREFIX = "(광고)";
  public static final String ADVERTISEMENT_KR_CONTENT_PREFIX = "(광고)({{" + PARAMETER_KR_SENDER_NAME + "}})";
  public static final String ADVERTISEMENT_KR_OPT_OUT_CONTENT_SUFFIX = "무료수신거부 ";
  public static final LocalTime ADVERTISEMENT_KR_START_TIME = LocalTime.of(8, 0);
  public static final LocalTime ADVERTISEMENT_KR_END_TIME = LocalTime.of(21, 0);
  public static final Set<String> RESERVED_PARAMETERS_KR = Set.of(PARAMETER_KR_SENDER_NAME);

}
