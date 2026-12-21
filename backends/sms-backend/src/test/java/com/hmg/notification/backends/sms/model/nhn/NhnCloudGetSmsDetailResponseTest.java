package com.hmg.notification.backends.sms.model.nhn;


import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class NhnCloudGetSmsDetailResponseTest {

  private final ObjectMapper objectMapper;

  public NhnCloudGetSmsDetailResponseTest() {
    this.objectMapper = new ObjectMapper();
    this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    var simpleModule = new SimpleModule();
    simpleModule.addDeserializer(ZonedDateTime.class, new JsonDeserializer<>() {
      @Override
      public ZonedDateTime deserialize(
          JsonParser jsonParser,
          DeserializationContext deserializationContext) throws IOException, JacksonException {
        return ZonedDateTime.of(
            LocalDateTime.parse(
                jsonParser.getValueAsString(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd kk:mm:ss.S")), ZoneId.of("Asia/Seoul"));
      }
    });
    this.objectMapper.registerModule(simpleModule);
  }

  @Test
  @DisplayName(value = "json parse test")
  public void parseJsonTest_Success() throws JacksonException {
    // given
    // https://docs.nhncloud.com/ko/Notification/SMS/ko/api-guide/#sms_5
    var responseJson = """
        {
          "header": {
            "resultCode": 0,
            "resultMessage": "SUCCESS",
            "isSuccessful": true
          },
          "body": {
            "data": {
              "requestId": "20180810100630ReZQ6KZzAH0",
              "requestDate": "2018-08-10 10:06:30.0",
              "resultDate": "2018-08-10 10:06:42.0",
              "templateId": "TemplateId",
              "templateName": "템플릿명",
              "categoryId": 0,
              "categoryName": "카테고리명",
              "body": "본문",
              "sendNo": "15446859",
              "countryCode": "82",
              "recipientNo": "01000000000",
              "msgStatus": "3",
              "msgStatusName": "성공",
              "resultCode": "1000",
              "resultCodeName": "성공",
              "telecomCode": 10001,
              "telecomCodeName": "SKT",
              "recipientSeq": 1,
              "sendType": "0",
              "messageType": "SMS",
              "messageCount": 1,
              "userId": "tester",
              "adYn": "N",
              "originCode": "123456789",
              "resultMessage": "",
              "senderGroupingKey": "SenderGroupingKey",
              "recipientGroupingKey": "RecipientGroupingKey",
              "dlr": {
                "dlrStatus": "DELIVERED",
                "networkCode": "12345",
                "errorCode": "0"
              }
            }
          }
        }""";

    // when
    var actual =
        objectMapper.readValue(responseJson, NhnCloudGetSmsDetailResponse.class);

    // then
    assertThat(actual.getHeader().getIsSuccessful()).isTrue();
    assertThat(actual.getBody()).isNotNull();
    assertThat(actual.getBody().data()).isNotNull();
    assertThat(actual.getBody().data().requestId()).isEqualTo("20180810100630ReZQ6KZzAH0");
  }
}