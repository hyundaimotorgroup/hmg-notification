package com.hmg.notification.integration.api.admin.service;

import com.hmg.notification.base.common.dto.admin.model.applications.TypedApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailLocalPartResult;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailSecurityDnsAttributes;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkChannelStatus;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsSenderNumberStatusResult;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyPlatformResult;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyListResult;
import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyResult;
import com.hmg.notification.base.common.dto.admin.model.product.ProductListResult;
import com.hmg.notification.base.common.dto.admin.model.product.ProductResult;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.rcs.model.setting.RcsWebhookEndpointResult;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.model.setting.webhook.WhatsAppWebhookEndpointResult;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayloadResult;
import com.hmg.notification.base.domain.rcs.template.model.dto.RcsTemplateDetailDto;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApiKeyListResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApiKeyResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.TypedApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailApplicationWithSecurityAttributesResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailLocalPartResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailSecurityAttributesResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk.KakaotalkApplicationWithChannelStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk.KakaotalkChannelStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.push.PushApplicationWithCertificateStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RcsApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RcsSenderResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.SmsApplicationWithStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.SmsStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp.WhatsAppApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.whatsapp.WhatsAppSenderResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeyPlatformResponse;
import com.hmg.notification.integration.api.admin.model.communication.billing.BillingKeyResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.ProductListResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.ProductResponse;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordMaskedSingleResponse;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateDetailResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.WhatsAppTemplateDetailResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.whatsapp.WhatsAppTemplateResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerListResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerRequest;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import com.hmg.notification.integration.api.admin.model.communication.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.admin.model.communication.whatsapp.record.GetWhatsAppRecordMaskedSingleResponse;
import com.hmg.notification.integration.api.admin.model.communication.whatsapp.record.GetWhatsAppRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.admin.model.dto.VendorPayerDto;
import com.hmg.notification.modules.csp.infobip.mapper.WhatsAppTemplateMapper;
import com.infobip.model.WhatsAppDefaultTemplateStructureApiData;
import jakarta.validation.constraints.NotNull;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.apache.commons.lang3.stream.Streams;

class CommunicationUtils {

  static ApiKeyListResponse toResponse(@NotNull final ApiKeyListResult result) {
    return ApiKeyListResponse.builder()
        .apiKeys(result.apiKeys().stream().map(ApiKeyResult::apiKey).map(UUID::toString).toList())
        .build();
  }

  static ProductListResponse toResponse(@NotNull final ProductListResult result) {
    return ProductListResponse.builder()
        .products(result.products().stream().map(CommunicationUtils::toResponse).toList())
        .build();
  }

  static TypedApplicationResponse toResponse(
      @NotNull final TypedApplicationResult application) {
    return TypedApplicationResponse.builder()
        .applicationType(application.type())
        .applicationId(application.applicationId().toString())
        .productId(application.productId().toString())
        .vendorPayer(toResponse(application.vendorPayer()))
        .name(application.name())
        .description(application.description())
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static ApplicationResponse toResponse(@NotNull final PushApplicationResult result) {
    return ApplicationResponse.builder()
        .productId(result.productId().toString())
        .applicationId(result.applicationId().toString())
        .vendorPayer(toResponse(result.vendorPayer()))
        .applicationRegion(result.applicationRegion())
        .vendorRegion(result.vendorRegion())
        .name(result.name())
        .description(result.description())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static PushApplicationWithCertificateStatusResponse toResponse(
      @NotNull final PushApplicationResult result,
      @NotNull final List<? extends ApiKeyResult> apiKeys,
      @NotNull final Boolean apnsEnabled,
      @NotNull final Boolean gcmEnabled) {
    return PushApplicationWithCertificateStatusResponse.builder()
        .productId(result.productId().toString())
        .applicationId(result.applicationId().toString())
        .vendorPayer(toResponse(result.vendorPayer()))
        .region(result.applicationRegion())
        .vendorRegion(result.vendorRegion())
        .apiKeys(Streams.of(apiKeys).map(CommunicationUtils::toResponse).toList())
        .name(result.name())
        .description(result.description())
        .apnsArn(result.apnsAwsPlatformApplicationArn())
        .fcmArn(result.gcmAwsPlatformApplicationArn())
        .apnsEnabled(apnsEnabled)
        .fcmEnabled(gcmEnabled)
        .apnsSandbox(result.apnsSandbox())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static ApplicationResponse toResponse(@NotNull final EmailApplicationResult result) {
    return ApplicationResponse.builder()
        .productId(result.productId().toString())
        .applicationId(result.applicationId().toString())
        .vendorPayer(toResponse(result.vendorPayer()))
        .name(result.name())
        .description(result.description())
        .applicationRegion(result.applicationRegion())
        .vendorRegion(result.vendorRegion())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static ApplicationResponse toResponse(@NotNull final SmsApplicationResult result) {
    return ApplicationResponse.builder()
        .productId(result.productId().toString())
        .applicationId(result.applicationId().toString())
        .vendorPayer(toResponse(result.vendorPayer()))
        .name(result.name())
        .description(result.description())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static ApplicationResponse toResponse(@NotNull final KakaotalkApplicationResult result) {
    return ApplicationResponse.builder()
        .productId(result.productId().toString())
        .applicationId(result.applicationId().toString())
        .vendorPayer(toResponse(result.vendorPayer()))
        .name(result.name())
        .description(result.description())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static KakaotalkApplicationWithChannelStatusResponse toResponse(
      @NotNull final KakaotalkApplicationResult application,
      final List<? extends ApiKeyResult> apiKeys,
      final KakaotalkChannelStatus channelStatus) {
    return KakaotalkApplicationWithChannelStatusResponse.builder()
        .productId(application.productId().toString())
        .applicationId(application.applicationId().toString())
        .vendorPayer(toResponse(application.vendorPayer()))
        .name(application.name())
        .description(application.description())
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .channelId(application.channelId())
        .categoryCode(application.channelCategoryCode())
        .apiKeys(Streams.of(apiKeys).map(CommunicationUtils::toResponse).toList())
        .channelRegistrationStatus(application.channelRegistrationStatus().toString())
        .channelStatus(Optional.ofNullable(channelStatus)
            .map(CommunicationUtils::toResponse)
            .orElse(null))
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static KakaotalkChannelStatusResponse toResponse(@NotNull final KakaotalkChannelStatus channelStatus) {
    return KakaotalkChannelStatusResponse.builder()
        .status(channelStatus.status())
        .statusName(channelStatus.statusName())
        .kakaoStatus(channelStatus.kakaoStatus())
        .kakaoStatusName(channelStatus.kakaoStatusName())
        .kakaoProfileStatus(channelStatus.kakaoProfileStatus())
        .kakaoProfileStatusName(channelStatus.kakaoProfileStatusName())
        .profileSpamLevel(channelStatus.profileSpamLevel())
        .profileMessageSpamLevel(channelStatus.profileMessageSpamLevel())
        .dormant(channelStatus.dormant())
        .block(channelStatus.block())
        .initialUserRestriction(channelStatus.initialUserRestriction())
        .build();
  }

  static ApplicationResponse toResponse(@NotNull final WhatsAppApplicationResult result) {
    return ApplicationResponse.builder()
        .productId(result.productId().toString())
        .applicationId(result.applicationId().toString())
        .vendorPayer(toResponse(result.vendorPayer()))
        .applicationRegion(result.applicationRegion())
        .vendorRegion(result.vendorRegion())
        .name(result.name())
        .description(result.description())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static WhatsAppApplicationResponse toResponse(
      @NotNull final WhatsAppApplicationResult application,
      final List<? extends ApiKeyResult> apiKeys) {
    return WhatsAppApplicationResponse.builder()
        .productId(application.productId().toString())
        .applicationId(application.applicationId().toString())
        .vendorPayer(toResponse(application.vendorPayer()))
        .name(application.name())
        .description(application.description())
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .businessAccountId(application.businessAccountId())
        .sender(application.sender())
        .apiKeys(Streams.of(apiKeys).map(CommunicationUtils::toResponse).toList())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static WhatsAppSenderResponse toSenderResponse(
      @NotNull final WhatsAppApplicationResult application) {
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

  static ProductResponse toResponse(@NotNull final ProductResult result) {
    return ProductResponse.builder()
        .productId(result.productId())
        .name(result.name())
        .description(result.description())
        .phase(result.phase().name())
        .corpNo(result.corpNo())
        .gmdmCode(result.gmdmCode())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .updatedAt(result.updatedAt())
        .updatedBy(result.updatedBy())
        .build();
  }

  static EmailSecurityAttributesResponse toResponse(
      @NotNull final EmailSecurityDnsAttributes result) {
    return EmailSecurityAttributesResponse.builder()
        .dkimReady(result.dkimReady())
        .dkimPublicKey(result.dkimPublicKey())
        .dkimSelector(result.dkimSelector())
        .spfReady(result.spfReady())
        .spfDomain(result.spfDomain())
        .spfMxValue(result.spfMxValue())
        .spfTxtValue(result.spfTxtValue())
        .dmarcDomain(result.dmarcDomain())
        .dmarcValue(result.dmarcValue())
        .build();
  }

  static ApiKeyResponse toResponse(@NotNull final ApiKeyResult result) {
    return ApiKeyResponse.builder()
        .apiKey(result.apiKey())
        .enabled(result.enabled())
        .createdAt(result.createdAt())
        .createdBy(result.createdBy())
        .build();
  }

  static EmailApplicationWithSecurityAttributesResponse toResponse(
      @NotNull final EmailApplicationResult application,
      final List<? extends ApiKeyResult> apiKeys,
      final EmailSecurityDnsAttributes securityAttributes) {
    return EmailApplicationWithSecurityAttributesResponse.builder()
        .productId(application.productId().toString())
        .applicationId(application.applicationId().toString())
        .vendorPayer(toResponse(application.vendorPayer()))
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .name(application.name())
        .description(application.description())
        .fromEmail(application.fromEmail())
        .fromName(application.fromName())
        .isDomainOnly(application.isDomainOnly())
        .apiKeys(Streams.of(apiKeys).map(CommunicationUtils::toResponse).toList())
        .securityAttributes(toResponse(securityAttributes))
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static SmsStatusResponse toResponse(final SmsSenderNumberStatusResult result) {
    return SmsStatusResponse.builder()
        .use(result.use())
        .block(result.block())
        .blockReason(result.blockReason())
        .build();
  }

  static SmsApplicationWithStatusResponse toResponse(
      @NotNull final SmsApplicationResult application,
      final List<? extends ApiKeyResult> apiKeys,
      final SmsSenderNumberStatusResult status) {
    return SmsApplicationWithStatusResponse.builder()
        .productId(application.productId().toString())
        .applicationId(application.applicationId().toString())
        .vendorPayer(toResponse(application.vendorPayer()))
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .name(application.name())
        .description(application.description())
        .senderNumber(application.senderNumber())
        .apiKeys(Streams.of(apiKeys).map(CommunicationUtils::toResponse).toList())
        .internationalSendingEnabled(application.internationalSendingEnabled())
        .smsTargetType(application.smsTargetType())
        .smsTargetPropertyType(application.smsTargetPropertyType())
        .status(toResponse(status))
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static BillingKeyResponse toResponse(final BillingKeyResult billingKey) {
    return BillingKeyResponse.builder()
        .id(billingKey.id().toString())
        .productId(billingKey.productId().toString())
        .billingKey(billingKey.billingKey())
        .description(billingKey.description())
        .deleted(billingKey.deleted())
        .createdAt(billingKey.createdAt())
        .createdBy(billingKey.createdBy())
        .deletedAt(billingKey.deletedAt())
        .deletedBy(billingKey.deletedBy())
        .build();
  }

  static BillingKeyPlatformResponse toResponse(BillingKeyPlatformResult billingKeyPlatformResult) {
    return BillingKeyPlatformResponse.builder()
        .id(billingKeyPlatformResult.id())
        .productId(billingKeyPlatformResult.productId())
        .productName(billingKeyPlatformResult.productName())
        .billingKey(billingKeyPlatformResult.billingKey())
        .cspBillingKey(billingKeyPlatformResult.cspBillingKey())
        .description(billingKeyPlatformResult.description())
        .sendType(billingKeyPlatformResult.sendType())
        .build();
  }

  static EmailLocalPartResponse toResponse(EmailLocalPartResult localPart) {
    return EmailLocalPartResponse.builder()
        .localPart(localPart.localPart())
        .fromName(localPart.fromName())
        .createdAt(localPart.createdAt())
        .build();
  }

  static WhatsAppTemplateResponse toResponse(
      final WhatsAppTemplatePayloadResult whatsAppTemplateDto) {
    return WhatsAppTemplateResponse.builder()
        .templateId(whatsAppTemplateDto.entryId())
        .productId(whatsAppTemplateDto.productId())
        .senderNumber(whatsAppTemplateDto.sender())
        .businessAccountId(whatsAppTemplateDto.businessAccountId())
        .name(whatsAppTemplateDto.name())
        .label(whatsAppTemplateDto.label())
        .category(whatsAppTemplateDto.category())
        .language(whatsAppTemplateDto.language())
        .description(whatsAppTemplateDto.description())
        .status(whatsAppTemplateDto.status())
        .statusReason(whatsAppTemplateDto.statusReason())
        .createdAt(whatsAppTemplateDto.createdAt())
        .createdBy(whatsAppTemplateDto.createdBy())
        .updatedAt(whatsAppTemplateDto.updatedAt())
        .updatedBy(whatsAppTemplateDto.updatedBy())
        .build();
  }

  static WhatsAppTemplateDetailResponse toResponse(final WhatsAppTemplatePayloadResult whatsAppTemplateDto, final WhatsAppDefaultTemplateStructureApiData structure) {
    return WhatsAppTemplateDetailResponse.builder()
        .templateId(whatsAppTemplateDto.entryId())
        .productId(whatsAppTemplateDto.productId())
        .senderNumber(whatsAppTemplateDto.sender())
        .businessAccountId(whatsAppTemplateDto.businessAccountId())
        .name(whatsAppTemplateDto.name())
        .label(whatsAppTemplateDto.label())
        .category(whatsAppTemplateDto.category())
        .language(whatsAppTemplateDto.language())
        .description(whatsAppTemplateDto.description())
        .structure(WhatsAppTemplateMapper.toWhatsAppTemplateStructure(structure))
        .status(whatsAppTemplateDto.status())
        .statusReason(whatsAppTemplateDto.statusReason())
        .quality(whatsAppTemplateDto.quality())
        .createdAt(whatsAppTemplateDto.createdAt())
        .createdBy(whatsAppTemplateDto.createdBy())
        .updatedAt(whatsAppTemplateDto.updatedAt())
        .updatedBy(whatsAppTemplateDto.updatedBy())
        .build();
  }

  static WebhookEndpointResponse toResponse(WhatsAppWebhookEndpointResult endpoint) {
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

  static GetWhatsAppRecordMaskedSingleResponse toMaskedResponse(final WhatsAppRecordResult result) {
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
        result.failedReason()
    );
  }

  static GetWhatsAppRecordUnmaskedSingleResponse toUnmaskedResponse(final WhatsAppRecordResult result) {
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
        result.failedReason()
    );
  }

  static RcsTemplateResponse toResponse(final RcsTemplateResult rcsTemplateResult) {
    return RcsTemplateResponse.builder()
        .templateId(rcsTemplateResult.entryId())
        .productId(rcsTemplateResult.productId())
        .name(rcsTemplateResult.name())
        .label(rcsTemplateResult.label())
        .description(rcsTemplateResult.description())
        .content(rcsTemplateResult.content())
        .createdAt(rcsTemplateResult.createdAt())
        .createdBy(rcsTemplateResult.createdBy())
        .updatedAt(rcsTemplateResult.updatedAt())
        .updatedBy(rcsTemplateResult.updatedBy())
        .build();
  }

  static RcsTemplateDetailResponse toDetailResponse(final RcsTemplateDetailDto rcsTemplateDetailDto) {
    return RcsTemplateDetailResponse.builder()
        .templateId(rcsTemplateDetailDto.entryId())
        .productId(rcsTemplateDetailDto.productId())
        .name(rcsTemplateDetailDto.name())
        .label(rcsTemplateDetailDto.label())
        .description(rcsTemplateDetailDto.description())
        .content(rcsTemplateDetailDto.content())
        .createdAt(rcsTemplateDetailDto.createdAt())
        .createdBy(rcsTemplateDetailDto.createdBy())
        .updatedAt(rcsTemplateDetailDto.updatedAt())
        .updatedBy(rcsTemplateDetailDto.updatedBy())
        .build();
  }

  static ApplicationResponse toResponse(RcsApplicationResult application) {
    return ApplicationResponse.builder()
        .productId(Objects.toString(application.productId(), null))
        .applicationId(Objects.toString(application.applicationId(), null))
        .name(application.name())
        .description(application.description())
        .applicationRegion(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .vendorPayer(toResponse(application.vendorPayer()))
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static RcsApplicationResponse toResponse(
      final RcsApplicationResult application,
      final List<? extends ApiKeyResult> apiKeys) {
    return RcsApplicationResponse.builder()
        .productId(Objects.toString(application.productId(), null))
        .applicationId(Objects.toString(application.applicationId(), null))
        .name(application.name())
        .description(application.description())
        .region(application.applicationRegion())
        .vendorRegion(application.vendorRegion())
        .apiKeys(
            Stream.ofNullable(apiKeys)
                .flatMap(Collection::stream)
                .map(CommunicationUtils::toResponse)
                .toList()
        )
        .sender(application.sender())
        .brand(application.brand())
        .useCase(application.useCase())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static RcsSenderResponse toSenderResponse(
      final RcsApplicationResult application
  ) {
    return RcsSenderResponse.builder()
        .productId(Objects.toString(application.productId(), null))
        .applicationId(Objects.toString(application.applicationId(), null))
        .region(application.applicationRegion())
        .name(application.name())
        .description(application.description())
        .senderNumber(application.sender())
        .brand(application.brand())
        .useCase(application.useCase())
        .createdAt(application.createdAt())
        .createdBy(application.createdBy())
        .updatedAt(application.updatedAt())
        .updatedBy(application.updatedBy())
        .build();
  }

  static WebhookEndpointResponse toResponse(RcsWebhookEndpointResult endpoint) {
    return WebhookEndpointResponse.builder()
        .endpointId(endpoint.endpointId())
        .productId(Objects.toString(endpoint.productId(), null))
        .eventType(Objects.toString(endpoint.eventType(), null))
        .url(endpoint.url())
        .enabled(endpoint.enabled())
        .createdAt(endpoint.createdAt())
        .createdBy(endpoint.createdBy())
        .updateAt(endpoint.updatedAt())
        .updatedBy(endpoint.updatedBy())
        .build();
  }

  static GetRcsRecordMaskedSingleResponse toMaskedResponse(final RcsRecordResult result) {
    return new GetRcsRecordMaskedSingleResponse(
        result.entryId(),
        result.globalUniqueId(),
        result.sender(),
        result.recipientNumber(),
        result.templateId(),
        result.templateName(),
        result.trackingKey(),
        result.idempotencyKey(),
        result.status(),
        result.submittedAt(),
        result.requestedAt(),
        result.deliveredAt(),
        result.failedAt(),
        result.seenAt(),
        result.createdAt(),
        result.createdBy(),
        result.failedReason()
    );
  }

  static GetRcsRecordUnmaskedSingleResponse toUnmaskedResponse(final RcsRecordResult result) {
    return new GetRcsRecordUnmaskedSingleResponse(
        result.entryId(),
        result.globalUniqueId(),
        result.sender(),
        result.recipientNumber(),
        result.templateId(),
        result.templateName(),
        result.trackingKey(),
        result.idempotencyKey(),
        result.status(),
        result.submittedAt(),
        result.requestedAt(),
        result.deliveredAt(),
        result.failedAt(),
        result.seenAt(),
        result.createdAt(),
        result.createdBy(),
        result.failedReason()
    );
  }

  static VendorPayer fromRequest(final VendorPayerRequest request) {
    return new VendorPayerDto(
        request.payerName(),
        request.notificationTypes(),
        request.vendorType(),
        request.vendorId(),
        request.applicationRegions(),
        request.vendorRegions());
  }

  static VendorPayerListResponse toVendorPayersResponse(final List<? extends VendorPayerResult> results) {
    final var vendorPayers = Streams.of(results)
        .map(CommunicationUtils::toResponse)
        .toList();

    return new VendorPayerListResponse(vendorPayers);
  }

  static VendorPayerResponse toResponse(final VendorPayerResult result) {
    return new VendorPayerResponse(
        result.payerId(),
        result.payerName(),
        result.vendorType(),
        result.vendorId(),
        result.notificationTypes(),
        result.applicationRegions(),
        result.vendorRegions());
  }
}
