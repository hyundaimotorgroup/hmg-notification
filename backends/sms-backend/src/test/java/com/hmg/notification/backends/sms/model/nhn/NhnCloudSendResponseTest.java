package com.hmg.notification.backends.sms.model.nhn;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

public class NhnCloudSendResponseTest {

  private final ObjectMapper objectMapper;

  public NhnCloudSendResponseTest() {
    this.objectMapper = new ObjectMapper();
  }

  @Test
  @DisplayName(value = "json parse test")
  public void parseJsonTest_Success() {
    // given
    // https://docs.nhncloud.com/ko/Notification/SMS/ko/api-guide/#sms_1
    var responseJson = """
        {
          "header": {
            "isSuccessful": true,
            "resultCode": 0,
            "resultMessage": "SUCCESS"
          },
          "body": {
            "data": {
              "requestId": "20180810100630ReZQ6KZzAH0",
              "statusCode": "2",
              "senderGroupingKey": "SenderGroupingKey",
              "sendResultList": [
                {
                  "recipientNo": "01000000000",
                  "resultCode": 0,
                  "resultMessage": "SUCCESS",
                  "recipientSeq": 1,
                  "recipientGroupingKey": "RecipientGroupingKey"
                }
              ]
            }
          }
        }""";

    // when
    var actual =
        objectMapper.readValue(responseJson, NhnCloudSendResponse.class);

    // then
    assertThat(actual.getHeader().getIsSuccessful()).isTrue();
    assertThat(actual.getBody()).isNotNull();
    assertThat(actual.getBody().data()).isNotNull();
    assertThat(actual.getBody().data().requestId()).isEqualTo("20180810100630ReZQ6KZzAH0");
    assertThat(actual.getBody().data().sendResultList()).hasSize(1);
  }
}