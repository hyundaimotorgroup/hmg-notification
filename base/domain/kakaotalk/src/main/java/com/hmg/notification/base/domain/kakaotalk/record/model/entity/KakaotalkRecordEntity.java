package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordButtonDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.CreateKakaotalkRecordRepresentLinkDto;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Converts;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.stream.Streams;

@Entity
@Table(name = "kakaotalk_records")
@Converts({
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "receiverNumber"),
    @Convert(converter = EncryptedColumnConverter.class, attributeName = "content")
})
@SuperBuilder
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class KakaotalkRecordEntity extends KakaotalkRecord {

  // for single send
  public static KakaotalkRecordEntity initialState(
      UUID applicationId,
      UUID productId,
      UUID entryId,
      UUID templateId,
      String templateName,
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
      String categoryCode) {
    return KakaotalkRecordEntity.builder()
        .applicationId(applicationId)
        .productId(productId)
        .uniqueKey(new RecordUniqueKey(entryId, null, null))
        .templateId(templateId)
        .templateName(templateName)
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
        .status(KakaotalkRecordStatusType.REQUEST_ACCEPTED)
        .build();
  }

  public KakaotalkRecordDetailDto toDetailDto() {
    return KakaotalkRecordDetailDto.detailed(
        productId,
        applicationId,
        uniqueKey.getEntryId(),
        templateId,
        templateName,
        id,
        senderKey,
        receiverNumber,
        billingKey,
        templateCode,
        channelId,
        content,
        imageUrl,
        messageType,
        emphasizeType,
        securityFlag,
        categoryCode,
        Streams.of(buttons)
            .map(KakaotalkRecordButtonEntity::toDetailDto)
            .toList(),
        representLink == null ?
            null
            : representLink.toDetailDto(),
        status,
        requestedAt,
        submittedAt,
        deliveredAt,
        failedAt,
        failedReason,
        cspResultCode,
        requestId,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy);
  }

  // for bulk send
  public static KakaotalkRecordEntity afterInitialState(
      UUID applicationId,
      UUID productId,
      UUID entryId,
      Long collectorId,
      Long recordSequence,
      UUID templateId,
      String templateName,
      String senderKey,
      String receiverNumber,
      String billingKey,
      String templateCode,
      String channelId,
      String content,
      String messageType,
      String emphasizeType,
      Boolean securityFlag,
      String categoryCode,
      List<CreateKakaotalkRecordButtonDto> buttons,
      CreateKakaotalkRecordRepresentLinkDto representLink,
      KakaotalkRecordStatusType status,
      String requestId,
      Long recipientSeq,
      ZonedDateTime requestedAt,
      ZonedDateTime submittedAt,
      String failedReason,
      ZonedDateTime failedAt
  ) {
    return KakaotalkRecordEntity.builder()
        .applicationId(applicationId)
        .productId(productId)
        .uniqueKey(new RecordUniqueKey(entryId, collectorId, recordSequence))
        .templateId(templateId)
        .templateName(templateName)
        .senderKey(senderKey)
        .receiverNumber(receiverNumber)
        .billingKey(billingKey)
        .templateCode(templateCode)
        .channelId(channelId)
        .content(content)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .buttons(
            Streams.of(buttons)
                .map(CreateKakaotalkRecordButtonDto::toEntity)
                .toList()
        )
        .representLink(representLink != null ? representLink.toEntity() : null)
        .status(status)
        .requestId(requestId)
        .recipientSeq(recipientSeq)
        .requestedAt(requestedAt)
        .submittedAt(submittedAt)
        .failedReason(failedReason)
        .failedAt(failedAt)
        .build();
  }
}
