package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import com.hmg.notification.base.common.api.response.SingleResponse;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RecordResponse(
    String recordId,
    Integer recordNumber,
    String senderKey,
    String receiverNumber,
    String billingKey,
    String templateCode,
    String channelId,
    String content,
    String imageUrl,
    String messageType,
    String emphasizeType,
    Boolean securityFlag,
    String categoryCode,
    List<RecordButtonResponse> buttons,
    RecordRepresentLinkResponse representLink,
    String status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason,
    String resultCode,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy) implements SingleResponse<RecordResponse> {

  @Override
  public RecordResponse item() {
    return this;
  }

  public static RecordResponse of(
      String recordId,
      Integer recordNumber,
      String senderKey,
      String receiverNumber,
      String billingKey,
      String templateCode,
      String channelId,
      String content,
      String imageUrl,
      String messageType,
      String emphasizeType,
      Boolean securityFlag,
      String categoryCode,
      List<RecordButtonResponse> buttons,
      RecordRepresentLinkResponse representLink,
      String status,
      ZonedDateTime requestedAt,
      ZonedDateTime submittedAt,
      ZonedDateTime deliveredAt,
      ZonedDateTime failedAt,
      String failedReason,
      String resultCode,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy) {
    return RecordResponse.builder()
        .recordId(recordId)
        .recordNumber(recordNumber)
        .senderKey(senderKey)
        .receiverNumber(receiverNumber)
        .billingKey(billingKey)
        .templateCode(templateCode)
        .channelId(channelId)
        .content(content)
        .imageUrl(imageUrl)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .buttons(buttons)
        .representLink(representLink)
        .status(status)
        .requestedAt(requestedAt)
        .requestedAt(requestedAt)
        .submittedAt(submittedAt)
        .deliveredAt(deliveredAt)
        .failedAt(failedAt)
        .failedReason(failedReason)
        .resultCode(resultCode)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }
}
