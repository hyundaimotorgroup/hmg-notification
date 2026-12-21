package com.hmg.notification.integration.api.kakaotalk.service.management;

import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.sector.ResourceSector;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.whatsapp.WhatsAppApplicationService;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.sms.sector.model.dto.SectoredResourceDetailDto;
import com.hmg.notification.base.domain.whatsapp.record.WhatsAppRecordService;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppClient;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppWebhookService;
import com.hmg.notification.base.domain.whatsapp.template.WhatsAppTemplateService;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.CreateWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.SearchWhatsAppTemplateDto;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateDto;
import com.hmg.notification.integration.api.kakaotalk.mapper.WhatsCommunicationMapper;
import com.hmg.notification.integration.api.kakaotalk.model.management.webhook.WebhookEndpointResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record.GetWhatsAppRecordSliceRequest;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record.GetWhatsAppRecordSliceResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.record.GetWhatsAppRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.sender.WhatsAppSenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.template.WhatsAppTemplateDetailResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.template.WhatsAppTemplateListResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.whatsapp.template.WhatsAppTemplateResponse;
import com.hmg.notification.modules.csp.infobip.InfobipApiFactory;
import com.hmg.notification.modules.csp.infobip.mapper.WhatsAppTemplateMapper;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateInfobipApiRequest;
import com.infobip.ApiException;
import com.infobip.model.WhatsAppAuthenticationTemplatePublicApiRequest;
import com.infobip.model.WhatsAppCategory;
import com.infobip.model.WhatsAppLanguage;
import com.infobip.model.WhatsAppTemplateEditPublicApiRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.hibernate.validator.constraints.URL;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class WhatsAppAdminApiService {

  private final WhatsAppApplicationService whatsAppApplicationService;
  private final WhatsAppTemplateService whatsAppTemplateService;
  private final WhatsAppRecordService whatsAppRecordService;
  private final InfobipApiFactory infobipApiFactory;
  private final WhatsAppWebhookService whatsAppWebhookService;
  private final WhatsAppClient whatsAppClient;
  private final ResourceSectorService resourceSectorService;

  @Transactional(readOnly = true)
  public List<WhatsAppSenderResponse> getWhatsAppSenderList(
      final UUID productId,
      final String businessAccountId,
      final ApplicationRegion region,
      final Set<String> sectors) {
    var whatsAppApplications = whatsAppApplicationService.getFromProductId(productId, businessAccountId, region);

    return whatsAppApplications.stream()
        .map(WhatsCommunicationMapper::toSenderResponse)
        .toList();
  }

  @Transactional
  public WhatsAppTemplateResponse registerWhatsAppTemplate(
      final UUID productId,
      final UUID applicationId,
      final CreateWhatsAppTemplateDto createWhatsAppTemplateDto,
      final Set<String> sectors) {
    final var application = whatsAppApplicationService.getFromId(applicationId);

    try {
      final var request = createWhatsAppTemplateDto.category() == WhatsAppTemplateCategory.AUTHENTICATION
          ? new WhatsAppAuthenticationTemplatePublicApiRequest()
          .structure(WhatsAppTemplateMapper.toWhatsAppAuthenticationTemplateStructureApiData(createWhatsAppTemplateDto.structure()))
          .name(createWhatsAppTemplateDto.name())
          .language(WhatsAppLanguage.fromValue(createWhatsAppTemplateDto.language().code()))
          : new WhatsAppTemplateInfobipApiRequest(createWhatsAppTemplateDto.category().name())
              .structure(WhatsAppTemplateMapper.toWhatsAppDefaultTemplateStructureApiData(createWhatsAppTemplateDto.structure()))
              .name(createWhatsAppTemplateDto.name())
              .language(WhatsAppLanguage.fromValue(createWhatsAppTemplateDto.language().code()));

      var response = infobipApiFactory.getWhatsappClient(application.vendorPayer().vendorId()).createWhatsAppTemplate(application.sender(), request).execute();

      var whatsAppTemplateEntryDto = whatsAppTemplateService.createTemplateEntity(productId, applicationId, application.sender(), response.getBusinessAccountId(), createWhatsAppTemplateDto);
      var whatsAppTemplateDto = whatsAppTemplateService.createTemplatePayloadEntity(whatsAppTemplateEntryDto, response.getId(), response.getStatus().name(),
          createWhatsAppTemplateDto);

      var sector = SectoredResourceDetailDto.builder()
          .productId(productId)
          .applicationType(ApplicationType.WHATSAPP)
          .resourceType(SectoredResourceType.TEMPLATE)
          .resourceId(whatsAppTemplateDto.entryId())
          .build();

      applySector(sector, sectors);

      return WhatsCommunicationMapper.toResponse(whatsAppTemplateDto);
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to register the Template API from Infobip WhatsApp. productId: {}, applicationId: {}, createWhatsAppTemplateDto: {}, reason: {}",
          productId, applicationId, createWhatsAppTemplateDto, description);

      throw AdminException.of(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED, String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description));
    }
  }

  @Transactional
  public WhatsAppTemplateResponse updateWhatsAppTemplate(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId,
      final WhatsAppTemplateLanguage language,
      final UpdateWhatsAppTemplateDto updateWhatsAppTemplateDto) {
    final var application = whatsAppApplicationService.getFromId(applicationId);
    final var whatsAppTemplate = whatsAppTemplateService.getTemplate(productId, applicationId, templateId, language);

    final var structureApiData = updateWhatsAppTemplateDto.category() == WhatsAppTemplateCategory.AUTHENTICATION
        ? WhatsAppTemplateMapper.toWhatsAppAuthenticationTemplateStructureApiData(updateWhatsAppTemplateDto.structure())
        : WhatsAppTemplateMapper.toWhatsAppDefaultTemplateStructureApiData(updateWhatsAppTemplateDto.structure());

    final var request = new WhatsAppTemplateEditPublicApiRequest()
        .category(WhatsAppCategory.fromValue(updateWhatsAppTemplateDto.category().name()))
        .structure(structureApiData);

    try {
      infobipApiFactory.getWhatsappClient(application.vendorPayer().vendorId()).editWhatsappTemplate(application.sender(), whatsAppTemplate.vendorTemplateId(), request).execute();

      var whatsAppTemplateDto = whatsAppTemplateService.updateTemplate(productId, applicationId, templateId, language, updateWhatsAppTemplateDto);

      return WhatsCommunicationMapper.toResponse(whatsAppTemplateDto);
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to update the Template API from Infobip WhatsApp. productId: {}, applicationId: {}, templateId: {}, language: {}, updateWhatsAppTemplateDto: {}, reason: {}",
          productId, applicationId, templateId, language, updateWhatsAppTemplateDto, description);

      throw AdminException.of(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED, String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description));
    }
  }

  @Transactional(readOnly = true)
  public WhatsAppTemplateListResponse getWhatsAppTemplateList(final UUID productId, final SearchWhatsAppTemplateDto searchWhatsAppTemplate) {
    var whatsAppTemplateSlice = whatsAppTemplateService.getTemplateList(productId, searchWhatsAppTemplate);
    var templatesCount = whatsAppTemplateService.getTemplatesCount(productId, searchWhatsAppTemplate);

    return WhatsAppTemplateListResponse.builder()
        .templates(whatsAppTemplateSlice.stream()
            .map(WhatsCommunicationMapper::toResponse)
            .toList())
        .hasPrevious(whatsAppTemplateSlice.hasPrevious())
        .hasNext(whatsAppTemplateSlice.hasNext())
        .totalCount(templatesCount)
        .build();
  }

  @Transactional(readOnly = true)
  public WhatsAppTemplateDetailResponse getWhatsAppTemplate(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId,
      final WhatsAppTemplateLanguage language) {
    final var application = whatsAppApplicationService.getFromId(applicationId);

    var whatsAppTemplateDto = whatsAppTemplateService.getTemplate(productId, applicationId, templateId, language);

    try {
      var response = infobipApiFactory.getWhatsappClient(application.vendorPayer().vendorId()).getWhatsappTemplate(application.sender(), whatsAppTemplateDto.vendorTemplateId()).execute();

      return WhatsCommunicationMapper.toDetailResponse(whatsAppTemplateDto, response.getStructure());
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to get the Template API from Infobip WhatsApp. productId: {}, applicationId: {}, templateId: {}, language: {}, reason: {}",
          productId, applicationId, templateId, language, description);
      throw AdminException.of(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED, String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description));
    }
  }

  @Transactional
  public void deleteWhatsAppTemplate(
      final UUID productId,
      final UUID applicationId,
      final UUID templateId) {
    final var application = whatsAppApplicationService.getFromId(applicationId);
    final var whatsAppTemplateDto = whatsAppTemplateService.getTemplateEntity(productId, applicationId, templateId);

    try {
      infobipApiFactory.getWhatsappClient(application.vendorPayer().vendorId()).deleteWhatsAppTemplate(application.sender(), whatsAppTemplateDto.name()).execute();

      whatsAppTemplateService.deleteTemplate(productId, applicationId, templateId);
    } catch (ApiException e) {
      String description = getDescription(e);

      log.warn("Failed to delete the Template API from Infobip WhatsApp. productId: {}, applicationId: {}, templateId: {}, reason: {}",
          productId, applicationId, templateId, description);

      throw AdminException.of(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED, String.format(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED.getMessage(), description));
    }
  }

  @Transactional
  public WebhookEndpointResponse registerWebhookEndpoint(
      @NotNull final UUID productId,
      @NotNull final WhatsAppWebhookEventType eventType,
      @NotNull @NotBlank @URL final String url) {
    whatsAppClient.validate(productId, eventType, url);
    var endpoint = whatsAppWebhookService.register(productId, eventType, url);

    return WhatsCommunicationMapper.toWebhookResponse(endpoint);
  }

  @Transactional(readOnly = true)
  public List<WebhookEndpointResponse> getWebhookEndpoints(final UUID productId) {
    final var endpoints = whatsAppWebhookService.getAll(productId);

    return endpoints.stream().map(WhatsCommunicationMapper::toWebhookResponse).toList();
  }

  @Transactional
  public void deleteWebhookEndpoint(final UUID productId, final Integer endpointId) {
    whatsAppWebhookService.delete(productId, endpointId);
  }

  @Transactional
  public void enableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    whatsAppWebhookService.enable(productId, endpointId);
  }

  @Transactional
  public void disableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    whatsAppWebhookService.disable(productId, endpointId);
  }

  @Transactional(readOnly = true)
  public void validateWebhookEndpoint(
      final UUID productId,
      final WhatsAppWebhookEventType eventType,
      final String url) {
    whatsAppClient.validate(productId, eventType, url);
  }

  @Transactional(readOnly = true)
  public GetWhatsAppRecordSliceResponse getWhatsAppRecordSlice(
      final UUID productId,
      final Set<String> sectors,
      final GetWhatsAppRecordSliceRequest params,
      final ZonedDateTime from,
      final ZonedDateTime to) {
    final var records = whatsAppRecordService.getRecordSlice(
        productId,
        sectors,
        params.toSearchOptions(),
        from,
        to,
        params.page(),
        params.size());

    return GetWhatsAppRecordSliceResponse.builder()
        .records(records.map(WhatsCommunicationMapper::toMaskedResponse).toList())
        .hasPrevious(records.hasPrevious())
        .hasNext(records.hasNext())
        .build();
  }

  @Transactional(readOnly = true)
  public GetWhatsAppRecordUnmaskedSingleResponse getWhatsAppRecord(
      final UUID productId,
      final UUID recordEntryId,
      final Long recordNumber,
      final ZonedDateTime fromDate,
      final ZonedDateTime toDate) {
    final var record = whatsAppRecordService.getRecord(
        productId,
        recordEntryId,
        recordNumber,
        fromDate,
        toDate);

    return WhatsCommunicationMapper.toUnmaskedResponse(record);
  }

  @Transactional(readOnly = true)
  public Long countWhatsAppRecord(
      final UUID productId,
      final String trackingKey,
      final ZonedDateTime fromDate,
      final ZonedDateTime toDate) {
    return whatsAppRecordService.countRecords(
        productId,
        trackingKey,
        fromDate,
        toDate);
  }

  private Set<String> applySector(
      @NotNull final SectoredResource resource,
      @NotEmpty final Set<String> sectors) {
    final List<? extends ResourceSector> resourceSectors;
    if (!PredefinedSector.containsPrivileged(sectors)) {
      resourceSectors = resourceSectorService.replaceAll(
          resource,
          PredefinedSector.PRIVILEGED_SECTORS);
    } else {
      resourceSectors = resourceSectorService.replaceAll(resource, sectors);
    }

    return Streams.of(resourceSectors).map(ResourceSector::name).collect(Collectors.toSet());
  }

  private String getDescription(ApiException exception) {
    var details = exception.details();
    if (Objects.isNull(details.getViolations()) || details.getViolations().isEmpty()) {
      return details.getDescription();
    }

    var violations = details.getViolations().stream()
        .map(v -> v.getProperty() + ": " + v.getViolation())
        .collect(Collectors.joining(", "));

    return details.getDescription() + " (" + violations + ")";
  }
}