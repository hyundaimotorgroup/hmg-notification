package com.hmg.notification.backends.sms.verifier;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.utils.StringEncodeUtils;
import io.micrometer.common.util.StringUtils;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class SmsContentVerifier {

  // NOTE: For TRUNCATED_SEND max size
  private static final int SMS_INTERNATIONAL_MAX_SIZE = 134;

  // NOTE: For SPLIT_SEND max size
  // If we exceed sms size, AWS automatically split it into multiple messages
  // this values regarding multiple messages by split aws limitation size
  private static final int SMS_SPLIT_INTERNATIONAL_MAX_SIZE = 1260;

  private static final int EUC_KR_LMS_TITLE_MAX_BYTE_SIZE = 40;
  private static final int EUC_KR_LMS_BODY_MAX_BYTE_SIZE = 2000;
  private static final int EUC_KR_SMS_MAX_BODY_BYTE_SIZE = 90;

  private static final String EUC_KR_CHARSET = "euc-kr";
  private static final String UTF_16LE_CHARSET = StandardCharsets.UTF_16LE.displayName();

  private final StringEncodeUtils encodeUtils;

  public SmsContentVerifier(StringEncodeUtils encodeUtils) {
    this.encodeUtils = encodeUtils;
  }

  public String trimExceedContent(
      ApplicationRegion region, MessageSizeLimitPolicy messageSizeLimitPolicy, SmsType smsType, String title, String body) {
    if (StringUtils.isBlank(body))
      return body;

    if (StringUtils.isBlank(title))
      title = "";

    if (region == null || region == ApplicationRegion.KR) {
      if (messageSizeLimitPolicy == MessageSizeLimitPolicy.SPLIT_SEND) {
        throw SmsException.of("KR region don't support SPLIT_SEND yet",
            ErrorType.SMS_LIMIT_POLICY_NOT_SUPPORTED_ERROR);
      }

      if (smsType == SmsType.SMS) {
        return trimAsBytes(body, EUC_KR_SMS_MAX_BODY_BYTE_SIZE , EUC_KR_CHARSET);
      }
      if (smsType == SmsType.LMS || smsType == SmsType.MMS) {
        return trimAsBytes(body, EUC_KR_LMS_BODY_MAX_BYTE_SIZE - encodeUtils.getEncodedByteLength(title, EUC_KR_CHARSET), EUC_KR_CHARSET);
      }
    }

    if (messageSizeLimitPolicy == MessageSizeLimitPolicy.TRUNCATE_SEND) {
      if (encodeUtils.getEncodedByteLength(body, UTF_16LE_CHARSET) > SMS_INTERNATIONAL_MAX_SIZE) {
        return trimAsBytes(body, SMS_INTERNATIONAL_MAX_SIZE, UTF_16LE_CHARSET);
      }
    }

    if (messageSizeLimitPolicy == MessageSizeLimitPolicy.SPLIT_SEND) {
      if (encodeUtils.getEncodedByteLength(body, UTF_16LE_CHARSET) > SMS_SPLIT_INTERNATIONAL_MAX_SIZE) {
        return trimAsBytes(body, SMS_SPLIT_INTERNATIONAL_MAX_SIZE, UTF_16LE_CHARSET);
      }
    }

    return body;
  }

  public String trimExceedTitle(ApplicationRegion region, MessageSizeLimitPolicy messageSizeLimitPolicy, SmsType type,
      String title) {
    if (messageSizeLimitPolicy != MessageSizeLimitPolicy.TRUNCATE_SEND || StringUtils.isBlank(title)) {
      return title;
    }

    if ((type == SmsType.LMS || type == SmsType.MMS) && region == null
        || region == ApplicationRegion.KR) {
      return trimAsBytes(title, EUC_KR_LMS_TITLE_MAX_BYTE_SIZE, EUC_KR_CHARSET);
    }
    return title;
  }

  public boolean isContentExceeded(ApplicationRegion region, SmsType type, String title,
      String body) {
    if (region == null || region == ApplicationRegion.KR) {
      return isKrContentExceeded(type, title, body);
    }

    return body.length() > SMS_INTERNATIONAL_MAX_SIZE;
  }

  private boolean isKrContentExceeded(SmsType type, String title, String body) {
    if (type == SmsType.SMS) {
      return encodeUtils.getEncodedByteLength(body, EUC_KR_CHARSET) > EUC_KR_SMS_MAX_BODY_BYTE_SIZE;
    }

    if (type == SmsType.LMS || type == SmsType.MMS) {
      int bodyLength = encodeUtils.getEncodedByteLength(body, EUC_KR_CHARSET);
      int titleLength = encodeUtils.getEncodedByteLength(title, EUC_KR_CHARSET);
      return titleLength > EUC_KR_LMS_TITLE_MAX_BYTE_SIZE
          || titleLength + bodyLength > EUC_KR_LMS_BODY_MAX_BYTE_SIZE;
    }

    return false;
  }

  private String trimAsBytes(String content, int maxBytes, String charset) {
    StringBuilder sb = new StringBuilder();
    int currentByte = 0;

    for (int i = 0; i < content.length(); i++) {
      String character = String.valueOf(content.charAt(i));
      int byteLength = encodeUtils.getEncodedByteLength(character, charset);

      if (currentByte + byteLength > maxBytes) {
        break;
      }

      sb.append(character);
      currentByte += byteLength;
    }
    return sb.toString();
  }

}
