package com.hmg.notification.integration.api.kakaotalk.service.management;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.domain.admin.applications.rcs.RcsApplicationService;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookClient;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookService;
import com.hmg.notification.base.domain.rcs.template.RcsTemplateService;
import com.hmg.notification.base.domain.rcs.template.model.dto.CreateRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.SearchRcsTemplateDto;
import com.hmg.notification.base.domain.rcs.template.model.dto.UpdateRcsTemplateDto;
import com.hmg.notification.integration.api.kakaotalk.mapper.RcsCommunicationMapper;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record.GetRcsRecordSliceRequest;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record.GetRcsRecordSliceResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.record.GetRcsRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.sender.RcsSenderResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template.RcsTemplateDetailResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template.RcsTemplateListResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.rcs.template.RcsTemplateResponse;
import com.hmg.notification.integration.api.kakaotalk.model.management.webhook.WebhookEndpointResponse;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class RcsAdminApiService {

  private final RcsTemplateService rcsTemplateService;
  private final RcsApplicationService applicationService;
  private final RcsWebhookService rcsWebhookService;
  private final RcsWebhookClient rcsWebhookClient;
  private final RcsRecordService rcsRecordService;

  @Transactional
  public RcsTemplateResponse registerRcsTemplate(
      final UUID productId,
      final UUID applicationId,
      final CreateRcsTemplateDto createRcsTemplateDto) {
    var rcsTemplateResult = rcsTemplateService.createTemplate(productId, applicationId, createRcsTemplateDto);

    return RcsCommunicationMapper.toResponse(rcsTemplateResult);
  }

  @Transactional
  public RcsTemplateResponse updateRcsTemplate(
      final UUID productId,
      final UUID templateId,
      final UpdateRcsTemplateDto updateRcsTemplateDto) {
    var rcsTemplateResult = rcsTemplateService.updateTemplate(productId, templateId, updateRcsTemplateDto);

    return RcsCommunicationMapper.toResponse(rcsTemplateResult);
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
            .map(RcsCommunicationMapper::toResponse)
            .toList())
        .totalCount(totalCount)
        .hasPrevious(templateSlice.hasPrevious())
        .hasNext(templateSlice.hasNext())
        .build();
  }

  @Transactional(readOnly = true)
  public RcsTemplateDetailResponse getRcsTemplate(final UUID productId, final UUID entryId) {
    final var template = rcsTemplateService.getTemplate(productId, entryId);

    return RcsCommunicationMapper.toDetailResponse(template);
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

    return RcsCommunicationMapper.toWebhookResponse(result);
  }

  @Transactional(readOnly = true)
  public List<WebhookEndpointResponse> getWebhookEndpoints(final UUID productId) {
    final var endpoints = rcsWebhookService.getAll(productId);

    return endpoints.stream()
        .map(RcsCommunicationMapper::toWebhookResponse)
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
        .map(RcsCommunicationMapper::toSenderResponse)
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
        .map(RcsCommunicationMapper::toMaskedResponse)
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

    return RcsCommunicationMapper.toUnmaskedResponse(record);
  }
}