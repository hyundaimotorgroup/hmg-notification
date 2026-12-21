package com.hmg.notification.integration.api.kakaotalk.model.communication.send;

import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordButtonResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordRepresentLinkResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record SendSingleResponse(
    String recordId,
    String receiverNumber,
    String templateCode,
    String channelId,
    String content,
    String messageType,
    String emphasizeType,
    Boolean securityFlag,
    String categoryCode,
    List<RecordButtonResponse> buttons,
    RecordRepresentLinkResponse representLink,
    String status,
    String failedReason,
    ZonedDateTime failedAt,
    ZonedDateTime requestedAt) {

  public static SendSingleResponse of(
      String recordId,
      String receiverNumber,
      String templateCode,
      String channelId,
      String content,
      String messageType,
      String emphasizeType,
      Boolean securityFlag,
      String categoryCode,
      List<RecordButtonResponse> buttons,
      RecordRepresentLinkResponse representLink,
      String status,
      String failedReason,
      ZonedDateTime failedAt,
      ZonedDateTime requestedAt) {
    return SendSingleResponse.builder()
        .recordId(recordId)
        .receiverNumber(receiverNumber)
        .templateCode(templateCode)
        .channelId(channelId)
        .content(content)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .buttons(buttons)
        .representLink(representLink)
        .status(status)
        .failedReason(failedReason)
        .failedAt(failedAt)
        .requestedAt(requestedAt)
        .build();
  }
}
