package com.hmg.notification.integration.api.push.model.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PushPayloadDtoTest {

  @Test
  public void commonPayloadUpdateTest_Success_ParentKeyIsNull() throws JacksonException {
    // given
    var objectMapper = new ObjectMapper();
    var payloadRawString = "{\"apnsPayload\":\"{\\\"aps\\\":{\\\"mutable-content\\\":1,\\\"category\\\":null}, \\\"data\\\": null}\",\"gcmPayload\":null,\"defaultPayload\":null,\"commonPayload\":{\"title\":\"Vehicle Status\",\"body\":\"Vehicle Off, but Tail lights still On.\",\"badge\":null,\"sound\":null,\"appLink\":\"kia://notification/lamp-status\"}}";
    var result = "{\"gcm\":\"{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\",\\\"message\\\":{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"}}}}\",\"default\":\"Vehicle Off, but Tail lights still On.\",\"apns_sandbox\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\",\"apns\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\"}";
    var payload = objectMapper.readValue(payloadRawString, PushPayloadDto.class);
    var expectedJsonObject = new JSONObject(result);

    // when
    var json = new JSONObject();
    json.put("apns", payload.toApns().toString());
    json.put("apns_sandbox", payload.toApns().toString());
    json.put("gcm", payload.toGcm().toString());
    json.put("default", payload.toDefault());

    // then
    Assertions.assertEquals(
        expectedJsonObject.toString(),
        json.toString());
  }

  @Test
  public void commonPayloadUpdateTest_Success_LastKeyIsNull() throws JacksonException {
    // given
    var objectMapper = new ObjectMapper();
    var payloadRawString = "{\"apnsPayload\":\"{\\\"aps\\\":{\\\"mutable-content\\\":1,\\\"category\\\":null}, \\\"data\\\": {\\\"appLink\\\": null}}\",\"gcmPayload\":null,\"defaultPayload\":null,\"commonPayload\":{\"title\":\"Vehicle Status\",\"body\":\"Vehicle Off, but Tail lights still On.\",\"badge\":null,\"sound\":null,\"appLink\":\"kia://notification/lamp-status\"}}";
    var result = "{\"gcm\":\"{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\",\\\"message\\\":{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"}}}}\",\"default\":\"Vehicle Off, but Tail lights still On.\",\"apns_sandbox\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\",\"apns\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\"}";
    var payload = objectMapper.readValue(payloadRawString, PushPayloadDto.class);
    var expectedJsonObject = new JSONObject(result);

    // when
    var json = new JSONObject();
    json.put("apns", payload.toApns().toString());
    json.put("apns_sandbox", payload.toApns().toString());
    json.put("gcm", payload.toGcm().toString());
    json.put("default", payload.toDefault());

    // then
    Assertions.assertEquals(
        expectedJsonObject.toString(),
        json.toString());
  }

  @Test
  public void commonPayloadUpdateTest_Success_LastKeyIsNotNull() throws JacksonException {
    // given
    var objectMapper = new ObjectMapper();
    var payloadRawString = "{\"apnsPayload\":\"{\\\"aps\\\":{\\\"mutable-content\\\":1,\\\"category\\\":null}, \\\"data\\\": {\\\"appLink\\\": \\\"wow\\\"}}\",\"gcmPayload\":null,\"defaultPayload\":null,\"commonPayload\":{\"title\":\"Vehicle Status\",\"body\":\"Vehicle Off, but Tail lights still On.\",\"badge\":null,\"sound\":null,\"appLink\":\"kia://notification/lamp-status\"}}";
    var result = "{\"gcm\":\"{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\",\\\"message\\\":{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"}}}}\",\"default\":\"Vehicle Off, but Tail lights still On.\",\"apns_sandbox\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"wow\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\",\"apns\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"wow\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\"}";
    var payload = objectMapper.readValue(payloadRawString, PushPayloadDto.class);
    var expectedJsonObject = new JSONObject(result);

    // when
    var json = new JSONObject();
    json.put("apns", payload.toApns().toString());
    json.put("apns_sandbox", payload.toApns().toString());
    json.put("gcm", payload.toGcm().toString());
    json.put("default", payload.toDefault());

    // then
    Assertions.assertEquals(
        expectedJsonObject.toString(),
        json.toString());
  }

  @Test
  public void commonPayloadUpdateTest_Success_NotUseGcmSystemField() throws JacksonException {
    // given
    var objectMapper = new ObjectMapper();
    var payloadRawString = "{\"apnsPayload\":\"{\\\"aps\\\":{\\\"mutable-content\\\":1,\\\"category\\\":null}, \\\"data\\\": {\\\"appLink\\\": \\\"wow\\\"}}\",\"gcmPayload\":null,\"defaultPayload\":null,\"commonPayload\":{\"title\":\"Vehicle Status\",\"body\":\"Vehicle Off, but Tail lights still On.\",\"badge\":null,\"sound\":null,\"appLink\":\"kia://notification/lamp-status\"}}";
    var result = "{\"gcm\":\"{\\\"data\\\":{\\\"message\\\":{\\\"notification\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"data\\\":{\\\"appLink\\\":\\\"kia://notification/lamp-status\\\"}}}}\",\"default\":\"Vehicle Off, but Tail lights still On.\",\"apns_sandbox\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"wow\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\",\"apns\":\"{\\\"data\\\":{\\\"appLink\\\":\\\"wow\\\"},\\\"aps\\\":{\\\"alert\\\":{\\\"title\\\":\\\"Vehicle Status\\\",\\\"body\\\":\\\"Vehicle Off, but Tail lights still On.\\\"},\\\"category\\\":null,\\\"mutable-content\\\":1}}\"}";
    var payload = objectMapper.readValue(payloadRawString, PushPayloadDto.class);
    var expectedJsonObject = new JSONObject(result);

    // when
    var json = new JSONObject();
    json.put("apns", payload.toApns().toString());
    json.put("apns_sandbox", payload.toApns().toString());
    json.put("gcm", payload.toGcm(false).toString());
    json.put("default", payload.toDefault());

    System.out.println(json);

    // then
    Assertions.assertEquals(
        expectedJsonObject.toString(),
        json.toString());
  }

}
