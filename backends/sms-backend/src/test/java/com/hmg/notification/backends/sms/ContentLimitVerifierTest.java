package com.hmg.notification.backends.sms;


import com.hmg.notification.backends.sms.verifier.SmsContentVerifier;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.utils.StringEncodeUtils;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class ContentLimitVerifierTest {

  private final StringEncodeUtils stringEncodeUtils = new StringEncodeUtils();
  private final SmsContentVerifier smsContentVerifier = new SmsContentVerifier(stringEncodeUtils);

  @Test
  @DisplayName("verify GSM-7 encoding test")
  void verifyGSM7() {
    // given
    String value = "한글";
    String value2 = " \r\n \n @£$¥èéùìòÇ\\nØø\\rÅåΔ_ΦΓΛΩΠΨΣΘΞÆæßÉ\\x20!\"#¤%&\\'()*+,-./0123456789:;<=>?¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà\\f^{}\\\\[~]|€";

    // when
    boolean result1 = stringEncodeUtils.isGSM(value);
    boolean result2 = stringEncodeUtils.isGSM(value2);

    // then
    Assertions.assertThat(result1).isEqualTo(false);
    Assertions.assertThat(result2).isEqualTo(true);
  }

  @DisplayName("verify GSM-7/USC-2 message overflow test when limit policy is TRUNCATE_SEND")
  @ParameterizedTest
  @CsvSource(value = {"a:67:false", "가:67:false", "a:66:true", "가:66:true"}, delimiter = ':')
  void verify_GSM_7_And_USC_2_Overflow_With_Truncated_Send(String startString, Integer input, Boolean isContains) {
    // given
    String content = startString.repeat(input) + "b";
    SmsType type = SmsType.SMS;
    ApplicationRegion region = ApplicationRegion.EU;

    // when
    var smsContent = smsContentVerifier.trimExceedContent(region, MessageSizeLimitPolicy.TRUNCATE_SEND, SmsType.SMS, "title", content);

    // then
    Assertions.assertThat(smsContent.contains("b")).isEqualTo(isContains);
  }

  @DisplayName("verify GSM-7/USC-2 message overflow test when limit policy is SPLIT_SEND")
  @ParameterizedTest
  @CsvSource(value = {"a:630:false", "가:630:false", "a:629:true", "가:629:true"}, delimiter = ':')
  void verify_GSM_7_And_USC_2_Overflow_With_Split_Send(String startString, Integer input, Boolean isContains) {
    // given
    String content = startString.repeat(input) + "b";
    ApplicationRegion region = ApplicationRegion.EU;

    // when
    var smsContent = smsContentVerifier.trimExceedContent(region, MessageSizeLimitPolicy.SPLIT_SEND, SmsType.SMS, "title", content);

    // then
    Assertions.assertThat(smsContent.contains("b")).isEqualTo(isContains);
  }


}
