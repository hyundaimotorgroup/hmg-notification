package com.hmg.notification.integration.api.admin.service;

import static com.hmg.notification.integration.api.admin.service.CommunicationUtils.toResponse;

import com.hmg.notification.backends.admin.model.application.rcs.RegisterRcsApplicationDto;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsSenderUseCase;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.common.dto.sector.ResourceSector;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.rcs.RcsApplicationService;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookClient;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookService;
import com.hmg.notification.base.domain.rcs.template.RcsTemplateService;
import com.hmg.notification.base.domain.rcs.template.model.dto.CreateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.SearchRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.UpdateRcsTemplateDto;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RcsApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.rcs.RcsSenderResponse;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordSliceRequest;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordSliceResponse;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateDetailResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateListResponse;
import com.hmg.notification.integration.api.admin.model.communication.template.rcs.RcsTemplateResponse;
import com.hmg.notification.integration.api.admin.model.communication.webhook.WebhookEndpointResponse;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class RcsAdminApiService {

  private final RcsTemplateService rcsTemplateService;
  private final VendorPayerService vendorPayerService;
  private final RcsApplicationService applicationService;
  private final ProductService productService;
  private final ResourceSectorService resourceSectorService;
  private final RcsWebhookService rcsWebhookService;
  private final RcsWebhookClient rcsWebhookClient;
  private final RcsRecordService rcsRecordService;

  @Transactional
  public ApplicationResponse registerRcsApplication(
      final String productId,
      final Long payerId,
      final String applicationRegion,
      final String vendorRegion,
      final String name,
      final String description,
      final String sender,
      final String brand,
      final RcsSenderUseCase useCase,
      final Set<String> sectors) {
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, applicationRegion);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = vendorPayerService.getById(payerId);
    if (vendorPayer == null ||
        !VendorPayerService.validateVendorAcceptable(vendorPayer, NotificationType.RCS, _applicationRegion, VendorRegion.GLOBAL)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    final var registerRcsApplication = RegisterRcsApplicationDto.builder()
        .productId(UUID.fromString(productId))
        .applicationRegion(_applicationRegion)
        .vendorRegion(_vendorRegion)
        .name(name)
        .description(description)
        .sender(sender)
        .brand(brand)
        .useCase(useCase)
        .sectors(sectors)
        .build();

    final var application = applicationService.create(
        registerRcsApplication.toCreateApplication(),
        sender,
        brand,
        useCase);

    final var apiKey = productService.addApiKey(
        application.productId(),
        application.applicationId()
    );

    final var storedSector = applySector(application.toResource(), sectors);

    productService.updateApiKeyState(application.productId(), apiKey, true);

    return toResponse(application.withSectors(sectors));
  }

  @Transactional(readOnly = true)
  public RcsApplicationResponse getRcsApplication(
      final UUID applicationId,
      final Set<String> sectors) {
    final var application = applicationService.getFromId(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw AdminException.of(
          "Failed to load RCS application; " + application,
          ErrorType.RCS_APPLICATION_LOAD_ERROR
      );
    }

    final var apiKeys = productService.getAllApiKeysFromApplicationId(applicationId);

    return toResponse(application, apiKeys);
  }

  @Transactional
  public ApplicationResponse updateRcsApplication(
      final String applicationId,
      final String name,
      final String description,
      final String region,
      final Set<String> sectors) {
    final var updateApplicationMeta = UpdateApplicationMetaDto.builder()
        .name(name)
        .description(description)
        .region(EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, region))
        .build();

    final var updateApplication = applicationService.updateMeta(
        UUID.fromString(applicationId),
        updateApplicationMeta
    );

    final var storedSector = applySector(
        updateApplication.toResource(),
        sectors
    );

    return toResponse(updateApplication.withSectors(storedSector));
  }

  @Transactional
  public void deleteRcsApplication(final String applicationId) {
    final var application = applicationService.disable(UUID.fromString(applicationId));

    resourceSectorService.disable(
        application.productId(),
        ApplicationType.RCS,
        SectoredResourceType.APPLICATION,
        application.applicationId()
    );
  }

  private Set<String> applySector(
      final SectoredResource resource,
      final Set<String> sectors
  ) {
    final List<? extends ResourceSector> resourceSectors = getResourceSectors(resource, sectors);

    return Streams.of(resourceSectors)
        .map(ResourceSector::name)
        .collect(Collectors.toSet());
  }

  private List<? extends ResourceSector> getResourceSectors(
      final SectoredResource resource,
      final Set<String> sectors
  ) {
    if (!PredefinedSector.containsPrivileged(sectors)) {
      return resourceSectorService.replaceAll(resource, PredefinedSector.PRIVILEGED_SECTORS);
    }
    return resourceSectorService.replaceAll(resource, sectors);
  }

  @Transactional
  public RcsTemplateResponse registerRcsTemplate(
      final UUID productId,
      final UUID applicationId,
      final CreateRcsTemplateDto createRcsTemplateDto) {
    var rcsTemplateResult = rcsTemplateService.createTemplate(productId, applicationId, createRcsTemplateDto);

    return toResponse(rcsTemplateResult);
  }

  @Transactional
  public RcsTemplateResponse updateRcsTemplate(
      final UUID productId,
      final UUID templateId,
      final UpdateRcsTemplateDto updateRcsTemplateDto) {
    var rcsTemplateResult = rcsTemplateService.updateTemplate(productId, templateId, updateRcsTemplateDto);

    return toResponse(rcsTemplateResult);
  }

  @Transactional(readOnly = true)
  public RcsTemplateListResponse getRcsTemplates(
      final UUID productId,
      final Set<String> sectors,
      final String name,
      final String label,
      final RcsContentType contentType,
      final Integer page,
      final Integer size
  ) {
    final var searchDto = SearchRcsTemplateDto.builder()
        .sectors(sectors)
        .name(name)
        .label(label)
        .contentType(contentType)
        .page(page)
        .size(size)
        .build();

    final var templateSlice = rcsTemplateService.getTemplates(productId, searchDto);
    final var totalCount = rcsTemplateService.getTemplatesCount(productId, searchDto);

    return RcsTemplateListResponse.builder()
        .templates(templateSlice.stream()
            .map(CommunicationUtils::toResponse)
            .toList())
        .totalCount(totalCount)
        .hasPrevious(templateSlice.hasPrevious())
        .hasNext(templateSlice.hasNext())
        .build();
  }

  @Transactional(readOnly = true)
  public RcsTemplateDetailResponse getRcsTemplate(final UUID productId, final UUID entryId) {
    final var template = rcsTemplateService.getTemplate(productId, entryId);

    return CommunicationUtils.toDetailResponse(template);
  }

  @Transactional
  public void deleteRcsTemplate(
      final UUID productId,
      final UUID templateId) {
    rcsTemplateService.deleteTemplate(productId, templateId);
  }

  @Transactional
  public WebhookEndpointResponse registerWebhookEndpoint(
      final UUID productId,
      final RcsWebhookEventType eventType,
      final String url) {
    rcsWebhookClient.validate(url, productId, eventType);

    var result = rcsWebhookService.register(
        productId,
        eventType,
        url);

    return toResponse(result);
  }

  @Transactional(readOnly = true)
  public List<WebhookEndpointResponse> getWebhookEndpoints(final UUID productId) {
    final var endpoints = rcsWebhookService.getAll(productId);

    return endpoints.stream()
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  @Transactional
  public void deleteWebhookEndpoint(final UUID productId, final Integer endpointId) {
    rcsWebhookService.delete(productId, endpointId);
  }

  @Transactional
  public void enableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    rcsWebhookService.enable(productId, endpointId);
  }

  @Transactional
  public void disableWebhookEndpoint(final UUID productId, final Integer endpointId) {
    rcsWebhookService.disable(productId, endpointId);
  }

  public void validateWebhookEndpoint(
      final String url,
      final UUID productId,
      final RcsWebhookEventType eventType
  ) {
    rcsWebhookClient.validate(url, productId, eventType);
  }


  public List<RcsSenderResponse> getRcsSenderList(
      final UUID productId,
      final ApplicationRegion region,
      final Set<String> sectors,
      final String sender,
      final String brand) {
    final var application = applicationService.getSenderList(
        productId,
        region,
        sectors,
        sender,
        brand
    );

    return application.stream()
        .map(CommunicationUtils::toSenderResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public GetRcsRecordSliceResponse getRcsRecordSlice(
      final UUID productId,
      final Set<String> sectors,
      final GetRcsRecordSliceRequest params,
      final ZonedDateTime inferredFrom,
      final ZonedDateTime inferredTo) {
    final var slice = rcsRecordService.getRecordSlice(
        productId,
        sectors,
        params.toSearchOption(),
        inferredFrom,
        inferredTo,
        params.page(),
        params.size()
    );

    final var records = Streams.of(slice.items())
        .map(CommunicationUtils::toMaskedResponse)
        .toList();

    return GetRcsRecordSliceResponse.builder()
        .records(records)
        .hasNext(slice.hasNext())
        .hasPrevious(slice.hasPrevious())
        .build();
  }

  @Transactional(readOnly = true)
  public Long countRcsRecord(
      final UUID productId,
      final String trackingKey,
      final ZonedDateTime from,
      final ZonedDateTime to) {
    return rcsRecordService.countRecord(
        productId,
        trackingKey,
        from,
        to
    );
  }

  public GetRcsRecordUnmaskedSingleResponse getRcsRecord(
      final UUID productId,
      final UUID recordEntryId,
      final Long recordNumber,
      final ZonedDateTime from,
      final ZonedDateTime to) {
    final var record = rcsRecordService.getRecord(
        productId,
        recordEntryId,
        recordNumber,
        from,
        to
    );

    return CommunicationUtils.toUnmaskedResponse(record);
  }
}
