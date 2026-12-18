package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordPreEncryptedEntity;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.RecordUniqueKey;
import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import jakarta.annotation.Nullable;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import org.apache.commons.lang3.stream.Streams;

@Builder(access = AccessLevel.PACKAGE, toBuilder = true)
public record CreateKakaotalkRecordDto(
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
    String imageUrl,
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
    ZonedDateTime failedAt) {

  public static CreateKakaotalkRecordDto from(
      UUID entryId,
      UUID applicationId,
      UUID productId,
      String senderKey,
      String receiverNumber,
      String billingKey,
      KakaotalkTemplateResult renderedTemplate) {
    return CreateKakaotalkRecordDto.builder()
        .applicationId(applicationId)
        .productId(productId)
        .entryId(entryId)
        .templateId(renderedTemplate.templateId())
        .templateName(renderedTemplate.name())
        .templateId(renderedTemplate.templateId())
        .senderKey(senderKey)
        .receiverNumber(receiverNumber)
        .billingKey(billingKey)
        .templateCode(renderedTemplate.templateCode())
        .channelId(renderedTemplate.channelId())
        .content(renderedTemplate.content())
        .imageUrl(renderedTemplate.imageUrl())
        .messageType(renderedTemplate.messageType())
        .emphasizeType(renderedTemplate.emphasizeType())
        .securityFlag(renderedTemplate.securityFlag())
        .categoryCode(renderedTemplate.categoryCode())
        .build();
  }

  public static CreateKakaotalkRecordDto from(
      KakaotalkRecordResult originalRecord) {
    return CreateKakaotalkRecordDto.builder()
        .applicationId(originalRecord.applicationId())
        .productId(originalRecord.productId())
        .entryId(originalRecord.entryId())
        .templateId(originalRecord.templateId())
        .templateName(originalRecord.templateName())
        .senderKey(originalRecord.senderKey())
        .receiverNumber(originalRecord.receiverNumber())
        .billingKey(originalRecord.billingKey())
        .templateCode(originalRecord.templateCode())
        .channelId(originalRecord.channelId())
        .content(originalRecord.content())
        .messageType(originalRecord.messageType())
        .emphasizeType(originalRecord.emphasizeType())
        .securityFlag(originalRecord.securityFlag())
        .categoryCode(originalRecord.categoryCode())
        .build();
  }

  public static CreateKakaotalkRecordDto from(
      UUID productId,
      UUID applicationId,
      UUID entryId,
      Long collectorId,
      Long recordSequence,
      String senderKey,
      String receiverNumber,
      String billingKey,
      @Nullable KakaotalkTemplateResult renderedTemplate,
      KakaotalkRecordStatusType status,
      ZonedDateTime requestedAt,
      String failedReason,
      ZonedDateTime failedAt) {
    var builder = CreateKakaotalkRecordDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(entryId)
        .collectorId(collectorId)
        .recordSequence(recordSequence)
        .senderKey(senderKey)
        .receiverNumber(receiverNumber)
        .billingKey(billingKey)
        .status(status)
        .requestedAt(requestedAt)
        .failedReason(failedReason)
        .failedAt(failedAt);
    return renderedTemplate != null ?
        builder
            .templateId(renderedTemplate.templateId())
            .templateName(renderedTemplate.name())
            .templateCode(renderedTemplate.templateCode())
            .channelId(renderedTemplate.channelId())
            .content(renderedTemplate.content())
            .messageType(renderedTemplate.messageType())
            .emphasizeType(renderedTemplate.emphasizeType())
            .securityFlag(renderedTemplate.securityFlag())
            .categoryCode(renderedTemplate.categoryCode())
            .buttons(
                Streams.of(renderedTemplate.buttons())
                    .map(button -> CreateKakaotalkRecordButtonDto.from(
                        button,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null)
                    )
                    .toList()
            )
            .representLink(
                renderedTemplate.representLink() == null ?
                    null
                    : CreateKakaotalkRecordRepresentLinkDto.from(renderedTemplate.representLink()))
            .build()
        : builder.build();
  }

  public CreateKakaotalkRecordDto withSubmitResult(
      String requestId,
      Long recipientSeq,
      ZonedDateTime submittedAt,
      KakaotalkRecordStatusType status,
      String failedReason,
      ZonedDateTime failedAt) {
    return this.toBuilder()
        .requestId(requestId)
        .recipientSeq(recipientSeq)
        .submittedAt(submittedAt)
        .status(status)
        .failedReason(failedReason)
        .failedAt(failedAt)
        .build();
  }

  // for single send
  public KakaotalkRecordEntity toEntity() {
    return KakaotalkRecordEntity.initialState(
        applicationId,
        productId,
        entryId,
        templateId,
        templateName,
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
        categoryCode);
  }

  // for bulk send
  public KakaotalkRecordEntity toEntityWithState() {
    return KakaotalkRecordEntity.afterInitialState(
        applicationId,
        productId,
        entryId,
        collectorId,
        recordSequence,
        templateId,
        templateName,
        senderKey,
        receiverNumber,
        billingKey,
        templateCode,
        channelId,
        content,
        messageType,
        emphasizeType,
        securityFlag,
        categoryCode,
        buttons,
        representLink,
        status,
        requestId,
        recipientSeq,
        requestedAt,
        submittedAt,
        failedReason,
        failedAt
    );
  }

  public KakaotalkRecordPreEncryptedEntity toEncryptedEntity(EncryptedColumnConverter converter) {
    return new KakaotalkRecordPreEncryptedEntity(this.toEntity(), converter);
  }

  public RecordUniqueKey getUniqueKey() {
    return entryId != null
        ? new RecordUniqueKey(entryId, collectorId, recordSequence)
        : null;
  }
}
