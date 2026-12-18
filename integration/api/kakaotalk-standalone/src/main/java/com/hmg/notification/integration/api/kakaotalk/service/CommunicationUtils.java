package com.hmg.notification.integration.api.kakaotalk.service;

import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.event.model.EventSubscriptionResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateButtonResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateRepresentLinkResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordButton;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordRepresentLink;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.webhook.KakaotalkWebhookEndpointResult;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateComment;
import com.hmg.notification.integration.api.kakaotalk.model.communication.event.SubscriptionResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordButtonResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordRepresentLinkResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.record.RecordsSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.send.SendSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.sender.SenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateResponse.TemplateButtonResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateResponse.TemplateRepresentLinkResponse;
import com.hmg.notification.integration.api.kakaotalk.model.communication.webhook.WebhookEndpointResponse;
import java.util.List;
import java.util.Objects;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.validation.annotation.Validated;

@Validated
class CommunicationUtils {

  static TemplateResponse toResponse(final KakaotalkTemplateResult template) {
    return TemplateResponse.of(
        template.templateId().toString(),
        template.name(),
        template.description(),
        template.templateCode(),
        template.channelId(),
        template.content(),
        template.imageUrl(),
        template.messageType(),
        template.emphasizeType(),
        template.securityFlag(),
        template.categoryCode(),
        Streams.of(template.buttons()).map(CommunicationUtils::toResponse).toList(),
        template.representLink() == null ?
            null
            : toResponse(template.representLink()),
        template.registrationStatus(),
        template.enabled(),
        template.comments(),
        template.createdAt(),
        template.createdBy(),
        template.updatedAt(),
        template.updatedBy()
    );
  }

  static TemplateResponse toResponse(final KakaotalkTemplateResult template, final List<TemplateComment> comments) {
    return TemplateResponse.of(
        template.templateId().toString(),
        template.name(),
        template.description(),
        template.templateCode(),
        template.channelId(),
        template.content(),
        template.imageUrl(),
        template.messageType(),
        template.emphasizeType(),
        template.securityFlag(),
        template.categoryCode(),
        Streams.of(template.buttons()).map(CommunicationUtils::toResponse).toList(),
        template.representLink() == null ?
            null
            : toResponse(template.representLink()),
        template.registrationStatus(),
        template.enabled(),
        comments,
        template.createdAt(),
        template.createdBy(),
        template.updatedAt(),
        template.updatedBy()
    );
  }

  static TemplateButtonResponse toResponse(final KakaotalkTemplateButtonResult button) {
    return TemplateButtonResponse.of(
        button.ordering(),
        button.type(),
        button.name(),
        button.linkMo(),
        button.linkPc(),
        button.schemeIos(),
        button.schemeAndroid(),
        button.bizFormId(),
        button.pluginId()
    );
  }

  static TemplateRepresentLinkResponse toResponse(final KakaotalkTemplateRepresentLinkResult representLink) {
    return TemplateRepresentLinkResponse.of(
        representLink.linkMo(),
        representLink.linkPc(),
        representLink.schemeIos(),
        representLink.schemeAndroid()
    );
  }

  static SendSingleResponse toResponse(
      final KakaotalkRecordEntryResult entry,
      final KakaotalkRecordResult record) {
    return SendSingleResponse.of(
        entry.entryId().toString(),
        record.receiverNumber(),
        record.templateCode(),
        record.channelId(),
        record.content(),
        record.messageType(),
        record.emphasizeType(),
        record.securityFlag(),
        record.categoryCode(),
        Streams.of(record.buttons())
            .map(CommunicationUtils::toResponse)
            .toList(),
        record.representLink() == null ?
            null
            : toResponse(record.representLink()),
        record.status().toString(),
        record.failedReason(),
        record.failedAt(),
        record.requestedAt()
    );
  }

  static RecordButtonResponse toResponse(final KakaotalkRecordButton button) {
    return RecordButtonResponse.of(
        button.ordering(),
        button.type(),
        button.name(),
        button.linkMo(),
        button.linkPc(),
        button.schemeIos(),
        button.schemeAndroid(),
        button.bizFormId(),
        button.pluginId()
    );
  }

  static RecordRepresentLinkResponse toResponse(final KakaotalkRecordRepresentLink representLink) {
    return RecordRepresentLinkResponse.of(
        representLink.linkMo(),
        representLink.linkPc(),
        representLink.schemeIos(),
        representLink.schemeAndroid()
    );
  }

  public static RecordEntryResponse toResponse(KakaotalkRecordEntryResult kakaotalkRecordEntryResult) {
    return RecordEntryResponse.of(
        kakaotalkRecordEntryResult.entryId().toString(),
        kakaotalkRecordEntryResult.sendType().name(),
        kakaotalkRecordEntryResult.publishedAt(),
        kakaotalkRecordEntryResult.requestClosedAt(),
        kakaotalkRecordEntryResult.submitClosedAt()
    );
  }

  public static RecordResponse toResponse(KakaotalkRecordResult kakaotalkRecordResult) {
    return RecordResponse.of(
        kakaotalkRecordResult.entryId().toString(),
        kakaotalkRecordResult.recordId(),
        kakaotalkRecordResult.senderKey(),
        kakaotalkRecordResult.receiverNumber(),
        kakaotalkRecordResult.billingKey(),
        kakaotalkRecordResult.templateCode(),
        kakaotalkRecordResult.channelId(),
        kakaotalkRecordResult.content(),
        kakaotalkRecordResult.imageUrl(),
        kakaotalkRecordResult.messageType(),
        kakaotalkRecordResult.emphasizeType(),
        kakaotalkRecordResult.securityFlag(),
        kakaotalkRecordResult.categoryCode(),
        Streams.of(kakaotalkRecordResult.buttons())
            .map(CommunicationUtils::toResponse)
            .toList(),
        kakaotalkRecordResult.representLink() == null ?
            null
            : toResponse(kakaotalkRecordResult.representLink()),
        kakaotalkRecordResult.status().toString(),
        kakaotalkRecordResult.requestedAt(),
        kakaotalkRecordResult.submittedAt(),
        kakaotalkRecordResult.deliveredAt(),
        kakaotalkRecordResult.failedAt(),
        kakaotalkRecordResult.failedReason(),
        kakaotalkRecordResult.cspResultCode(),
        kakaotalkRecordResult.createdAt(),
        kakaotalkRecordResult.createdBy(),
        kakaotalkRecordResult.updatedAt(),
        kakaotalkRecordResult.updatedBy()
    );
  }

  public static RecordsSingleResponse toSingleResponse(KakaotalkRecordResult kakaotalkRecordResult) {
    return RecordsSingleResponse.builder()
        .recordId(kakaotalkRecordResult.entryId().toString())
        .recordNumber(kakaotalkRecordResult.recordId())
        .receiverNumber(kakaotalkRecordResult.receiverNumber())
        .billingKey(kakaotalkRecordResult.billingKey())
        .channelId(kakaotalkRecordResult.channelId())
        .emphasizeType(kakaotalkRecordResult.emphasizeType())
        .submittedAt(kakaotalkRecordResult.submittedAt())
        .requestedAt(kakaotalkRecordResult.requestedAt())
        .deliveredAt(kakaotalkRecordResult.deliveredAt())
        .createdAt(kakaotalkRecordResult.createdAt())
        .createdBy(kakaotalkRecordResult.createdBy())
        .templateId(kakaotalkRecordResult.templateId() == null ? null : kakaotalkRecordResult.templateId().toString())
        .templateName(kakaotalkRecordResult.templateName())
        .status(kakaotalkRecordResult.status().toString())
        .failedReason(kakaotalkRecordResult.failedReason())
        .resultCode(kakaotalkRecordResult.cspResultCode())
        .build();
  }

  static SenderResponse toResponse(final KakaotalkApplicationResult result) {
    return SenderResponse.builder()
        .applicationId(result.applicationId().toString())
        .channelId(result.channelId())
        .channelSenderKey(result.channelSenderKey())
        .channelCategoryCode(result.channelCategoryCode())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static WebhookEndpointResponse toResponse(final KakaotalkWebhookEndpointResult endpoint) {
    return WebhookEndpointResponse.builder()
        .endpointId(endpoint.endpointId())
        .eventType(endpoint.eventType())
        .url(endpoint.url())
        .enabled(endpoint.enabled())
        .createdAt(endpoint.createdAt())
        .createdBy(endpoint.createdBy())
        .updateAt(endpoint.updatedAt())
        .updatedBy(endpoint.updatedBy())
        .build();
  }

  static SubscriptionResponse toResponse(final EventSubscriptionResult result) {
    return new SubscriptionResponse(
        result.id(),
        result.productId(),
        Objects.toString(result.notificationType(), null),
        Objects.toString(result.eventType(), null),
        result.groupId(),
        result.enabled(),
        result.createdAt(),
        result.createdBy(),
        result.updatedAt(),
        result.updatedBy()
    );
  }
}
