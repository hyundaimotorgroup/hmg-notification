package com.hmg.notification.integration.api.kakaotalk.mapper;

import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.model.setting.webhook.WhatsAppWebhookEndpointResult;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayloadResult;
import com.hmg.notification.integration.api.kakaotalk.model.management.vendor.VendorPayerResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record.GetWhatsAppRecordMaskedSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record.GetWhatsAppRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.sender.WhatsAppSenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.template.WhatsAppTemplateDetailResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.template.WhatsAppTemplateResponse;
import com.hmg.notification.modules.csp.infobip.mapper.WhatsAppTemplateMapper;
import com.infobip.model.WhatsAppDefaultTemplateStructureApiData;

public final class WhatsCommunicationMapper {

  private WhatsCommunicationMapper() {
  }

  public static VendorPayerResponse toResponse(final VendorPayerResult result) {
    return new VendorPayerResponse(
        result.payerId(),
        result.payerName(),
        result.vendorType(),
        result.vendorId(),
        result.notificationTypes(),
        result.applicationRegions(),
        result.vendorRegions());
  }

  public static WhatsAppSenderResponse toSenderResponse(final WhatsAppApplicationResult application) {
    return WhatsAppSenderResponse.builder()
        .productId(application.productId().toString())
        .applicationId(application.applicationId().toString())
        .vendorPayer(toResponse(application.vendorPayer()))
        .name(application.name())
        .description(application.description())
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .businessAccountId(application.businessAccountId())
        .senderNumber(application.sender())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  public static WhatsAppTemplateResponse toResponse(final WhatsAppTemplatePayloadResult template) {
    return WhatsAppTemplateResponse.builder()
        .templateId(template.entryId())
        .productId(template.productId())
        .senderNumber(template.sender())
        .businessAccountId(template.businessAccountId())
        .name(template.name())
        .label(template.label())
        .category(template.category())
        .language(template.language())
        .description(template.description())
        .status(template.status())
        .statusReason(template.statusReason())
        .createdAt(template.createdAt())
        .createdBy(template.createdBy())
        .updatedAt(template.updatedAt())
        .updatedBy(template.updatedBy())
        .build();
  }

  public static WhatsAppTemplateDetailResponse toDetailResponse(
      final WhatsAppTemplatePayloadResult template,
      final WhatsAppDefaultTemplateStructureApiData structure) {
    return WhatsAppTemplateDetailResponse.builder()
        .templateId(template.entryId())
        .productId(template.productId())
        .senderNumber(template.sender())
        .businessAccountId(template.businessAccountId())
        .name(template.name())
        .label(template.label())
        .category(template.category())
        .language(template.language())
        .description(template.description())
        .structure(WhatsAppTemplateMapper.toWhatsAppTemplateStructure(structure))
        .status(template.status())
        .statusReason(template.statusReason())
        .quality(template.quality())
        .createdAt(template.createdAt())
        .createdBy(template.createdBy())
        .updatedAt(template.updatedAt())
        .updatedBy(template.updatedBy())
        .build();
  }

  public static WebhookEndpointResponse toWebhookResponse(final WhatsAppWebhookEndpointResult endpoint) {
    return WebhookEndpointResponse.builder()
        .endpointId(endpoint.endpointId())
        .eventType(endpoint.eventType().name())
        .url(endpoint.url())
        .enabled(endpoint.enabled())
        .createdAt(endpoint.createdAt())
        .createdBy(endpoint.createdBy())
        .updateAt(endpoint.updatedAt())
        .updatedBy(endpoint.updatedBy())
        .build();
  }

  public static GetWhatsAppRecordMaskedSingleResponse toMaskedResponse(final WhatsAppRecordResult result) {
    return new GetWhatsAppRecordMaskedSingleResponse(
        result.entryId(),
        result.globalUniqueId(),
        result.sender(),
        result.recipientNumber(),
        result.templateId(),
        result.templateName(),
        result.trackingKey(),
        result.idempotencyKey(),
        result.submittedAt(),
        result.requestedAt(),
        result.deliveredAt(),
        result.seenAt(),
        result.createdAt(),
        result.failedAt(),
        result.createdBy(),
        result.status(),
        result.failedReason());
  }

  public static GetWhatsAppRecordUnmaskedSingleResponse toUnmaskedResponse(final WhatsAppRecordResult result) {
    return new GetWhatsAppRecordUnmaskedSingleResponse(
        result.entryId(),
        result.globalUniqueId(),
        result.sender(),
        result.recipientNumber(),
        result.templateId(),
        result.templateName(),
        result.trackingKey(),
        result.idempotencyKey(),
        result.submittedAt(),
        result.requestedAt(),
        result.deliveredAt(),
        result.seenAt(),
        result.createdAt(),
        result.failedAt(),
        result.createdBy(),
        result.status(),
        result.failedReason());
  }
}