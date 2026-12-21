package com.hmg.notification.backends.admin.model.kakaotalk;


import static org.assertj.core.api.Assertions.assertThat;

import com.hmg.notification.backends.admin.model.nhn.kakaotalk.NhnCloudSenderProfileResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;


public class NhnCloudSenderProfileResponseTest {

  private final ObjectMapper objectMapper;

  public NhnCloudSenderProfileResponseTest() {
    this.objectMapper = new ObjectMapper();
  }

  @Test
  @DisplayName(value = "json parse test")
  public void parseJsonTest_Success() {
    // given
    // https://docs.nhncloud.com/ko/Notification/KakaoTalk%20Bizmessage/ko/sender-api-guide-v2.3/#_9
    var responseJson = """
        {
            "header": {
                "resultCode": 0,
                "resultMessage": "success",
                "isSuccessful": true
            },
            "sender": {
                "plusFriendId": "@test-channel",
                "senderKey": "0000000000000000000000000000000000000000",
                "categoryCode": "01200040001",
                "status": "YSC03"
            }
        }""";

    // when
    var actual =
        objectMapper.readValue(responseJson, NhnCloudSenderProfileResponse.class);

    // then
    assertThat(actual.getHeader().getIsSuccessful()).isTrue();
    assertThat(actual.getData()).isNotNull();
    assertThat(actual.getData().senderKey()).isNotBlank();
  }
}