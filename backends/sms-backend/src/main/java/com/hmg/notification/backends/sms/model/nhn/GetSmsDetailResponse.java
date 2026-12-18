package com.hmg.notification.backends.sms.model.nhn;

import java.time.ZonedDateTime;

public record GetSmsDetailResponse(GetData data) {

  public record GetData(
      String requestId,
      ZonedDateTime requestDate,
      ZonedDateTime resultDate,
      String templateId,
      String templateName,
      Integer categoryId,
      String sendNo,
      String countryCode,
      String recipientNo,
      String msgStatus,
      String msgStatusName,
      String resultCode,
      String resultCodeName,
      String telecomCode,
      String telecomCodeName,
      Integer recipientSeq,
      String userId,
      String adTn,
      String originCode,
      String resultMessage,
      String senderGroupingKey,
      String recipientGroupingKey) {

  }
}
