package com.hmg.notification.modules.csp.nhn;

import java.util.Map;
import lombok.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nhncloud")
public record NhnCloudProperties(Endpoint sms,
                                 Endpoint ktb,
                                 String organizationId,
                                 String projectId) {

  public static final String SMS_SEND_MESSAGE = "sms-send-message";
  public static final String SMS_SEND_ADVERTISEMENT_MESSAGE = "sms-send-advertisement-message";
  public static final String MMS_SEND_MESSAGE = "mms-send-message";
  public static final String MMS_SEND_ADVERTISEMENT_MESSAGE = "mms-send-advertisement-message";
  public static final String MMS_UPLOAD_ATTACHMENT = "mms-upload-attachment";
  public static final String SMS_GET_DETAIL = "sms-get-detail";
  public static final String SMS_GET_SENDER_NUMBER = "sms-get-sender-number";
  public static final String SMS_GET_OPT_OUTED_NUMBERS = "sms-get-opt-outed-numbers";
  public static final String SMS_ADD_OPT_OUTED_NUMBER = "sms-add-opt-outed-number";
  public static final String SMS_REMOVE_OPT_OUTED_NUMBER = "sms-remove-opt-outed-number";
  public static final String SMS_GET_SINGLE_HISTORY = "sms-check-record";
  public static final String MMS_GET_SINGLE_HISTORY = "mms-check-record";
  public static final String KTB_REGISTER_TEMPLATE = "ktb-register-template";
  public static final String KTB_SEND_ALIMTALK_RAW_MESSAGE = "ktb-send-alimtalk-raw-message";
  public static final String KTB_GET_SENDER_PROFILE = "ktb-get-sender-profile";
  public static final String KTB_REGISTER_SENDER_PROFILE = "ktb-register-sender-profile";
  public static final String KTB_AUTHENTICATE_SENDER_PROFILE = "ktb-authenticate-sender-profile";
  public static final String KTB_TEMPLATE_CATEGORY_CODE = "ktb-template-category-code";
  public static final String KTB_GET_TEMPLATE_DETAIL = "ktb-get-template-detail";
  public static final String KTB_UPLOAD_TEMPLATE_IMAGE = "ktb-upload-template-image";
  public static final String KTB_GET_SINGLE_HISTORY = "ktb-check-record";

  public record Endpoint(
      String scheme,
      String domain,
      String appKey,
      String secretKey,
      Map<String, String> paths) {

    public String getUrl(@NonNull String path) {
      return this.scheme + "://" + this.domain + paths.get(path);
    }

    public String getUrl(@NonNull String scheme, @NonNull String domain, @NonNull String path) {
      return scheme + "://" + domain + paths.get(path);
    }
  }
}
