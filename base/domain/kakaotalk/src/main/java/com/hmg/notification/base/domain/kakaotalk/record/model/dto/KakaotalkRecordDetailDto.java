package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record KakaotalkRecordDetailDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    UUID templateId,
    String templateName,
    Integer recordId,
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
    List<KakaotalkRecordButtonDetailDto> buttons,
    KakaotalkRecordRepresentLinkDetailDto representLink,
    KakaotalkRecordStatusType status,
    ZonedDateTime requestedAt,
    ZonedDateTime submittedAt,
    ZonedDateTime deliveredAt,
    ZonedDateTime failedAt,
    String failedReason,
    String requestId,
    String cspResultCode,
    ZonedDateTime createdAt,
    String createdBy,
    ZonedDateTime updatedAt,
    String updatedBy)
    implements KakaotalkRecordResult {

  public static KakaotalkRecordDetailDto detailed(
      UUID productId,
      UUID applicationId,
      UUID entryId,
      UUID templateId,
      String templateName,
      Integer recordId,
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
      List<KakaotalkRecordButtonDetailDto> buttons,
      KakaotalkRecordRepresentLinkDetailDto representLink,
      KakaotalkRecordStatusType status,
      ZonedDateTime requestedAt,
      ZonedDateTime submittedAt,
      ZonedDateTime deliveredAt,
      ZonedDateTime failedAt,
      String failedReason,
      String cspResultCode,
      String requestId,
      ZonedDateTime createdAt,
      String createdBy,
      ZonedDateTime updatedAt,
      String updatedBy) {
    return KakaotalkRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(entryId)
        .templateId(templateId)
        .templateName(templateName)
        .recordId(recordId)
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
        .submittedAt(submittedAt)
        .deliveredAt(deliveredAt)
        .failedAt(failedAt)
        .failedReason(failedReason)
        .cspResultCode(cspResultCode)
        .requestId(requestId)
        .createdAt(createdAt)
        .createdBy(createdBy)
        .updatedAt(updatedAt)
        .updatedBy(updatedBy)
        .build();
  }

  public static KakaotalkRecordDetailDto simple(
      UUID entryId,
      UUID templateId,
      String templateName,
      Integer recordId,
      String receiverNumber,
      String billingKey,
      String templateCode,
      String channelId,
      String messageType,
      String emphasizeType,
      KakaotalkRecordStatusType status,
      ZonedDateTime requestedAt,
      ZonedDateTime submittedAt,
      ZonedDateTime deliveredAt,
      ZonedDateTime failedAt,
      String failedReason,
      String resultCode,
      ZonedDateTime createdAt,
      ZonedDateTime updatedAt) {
    return KakaotalkRecordDetailDto.builder()
        .entryId(entryId)
        .templateId(templateId)
        .templateName(templateName)
        .recordId(recordId)
        .receiverNumber(receiverNumber)
        .billingKey(billingKey)
        .templateCode(templateCode)
        .channelId(channelId)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .status(status)
        .requestedAt(requestedAt)
        .submittedAt(submittedAt)
        .deliveredAt(deliveredAt)
        .failedAt(failedAt)
        .failedReason(failedReason)
        .cspResultCode(resultCode)
        .createdAt(createdAt)
        .updatedAt(updatedAt)
        .build();
  }
}
