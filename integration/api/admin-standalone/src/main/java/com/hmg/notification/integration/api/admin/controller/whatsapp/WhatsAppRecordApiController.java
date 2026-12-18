package com.hmg.notification.integration.api.admin.controller.whatsapp;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.whatsapp.record.GetWhatsAppRecordSliceRequest;
import com.hmg.notification.integration.api.admin.model.communication.whatsapp.record.GetWhatsAppRecordSliceResponse;
import com.hmg.notification.integration.api.admin.model.communication.whatsapp.record.GetWhatsAppRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.admin.service.WhatsAppAdminApiService;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// TODO: delete - migrated to kakaotalk-standalone
@Slf4j
@RequiredArgsConstructor
@RestController
@Tag(name = "Record")
@RequestMapping("/api/v2/management/whatsapp/history")
@SecurityRequirements(
    {@SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
        @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)})
class WhatsAppRecordApiController {

  private final WhatsAppAdminApiService service;

  @GetMapping("/records")
  public GetWhatsAppRecordSliceResponse getWhatsAppRecordSlice(
      @Valid @NotNull final GetWhatsAppRecordSliceRequest params,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v2/management/whatsapp/history/records?{} requestBinding={}",
        params,
        requestBinding);

    final var inferredFrom = StringUtils.isBlank(params.fromDate()) ?
        null :
        ZonedDateTime.parse(params.fromDate());
    final var inferredTo = StringUtils.isBlank(params.toDate()) ?
        null :
        ZonedDateTime.parse(params.toDate());

    validateFromTo(inferredFrom, inferredTo);

    final var response = service.getWhatsAppRecordSlice(
        requestBinding.productId(),
        requestBinding.sectors(),
        params,
        inferredFrom,
        inferredTo);

    log.debug(
        "Get WhatsApp record entry slice succeeded; {}",
        response);

    return response;
  }

  @GetMapping("/record-entries/{recordEntryId}/records/{recordNumber}")
  public GetWhatsAppRecordUnmaskedSingleResponse getWhatsAppRecord(
      @PathVariable("recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") final String recordEntryId,
      @PathVariable("recordNumber") final Long recordNumber,
      @RequestParam(value = "fromDate") @DateTime(message = "[Query Parameter] {fromDate} must be datetime") final String fromDate,
      @RequestParam(value = "toDate") @DateTime(message = "[Query Parameter] {toDate} must be datetime") final String toDate,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v2/management/whatsapp/history/record-entries/{}/records/{}?fromDate={}&toDate={} requestBinding={}",
        recordEntryId,
        recordNumber,
        fromDate,
        toDate,
        requestBinding);

    final var inferredFrom = StringUtils.isBlank(fromDate) ?
        null :
        ZonedDateTime.parse(fromDate);
    final var inferredTo = StringUtils.isBlank(toDate) ?
        null :
        ZonedDateTime.parse(toDate);

    validateFromTo(inferredFrom, inferredTo);

    final var response = service.getWhatsAppRecord(
        requestBinding.productId(),
        UUID.fromString(recordEntryId),
        recordNumber,
        inferredFrom,
        inferredTo);

    log.debug(
        "Get WhatsApp record succeeded: {}",
        response);

    return response;
  }

  @GetMapping("/record-count")
  public Long countWhatsAppRecord(
      @RequestParam(value = "trackingKey", required = false) String trackingKey,
      @RequestParam(value = "fromDate") @DateTime(message = "[Query Parameter] {fromDate} must be datetime") final String fromDate,
      @RequestParam(value = "toDate") @DateTime(message = "[Query Parameter] {toDate} must be datetime") final String toDate,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v2/management/whatsapp/history/record-count?trackingKey={}&fromDate={}&toDate={} requestBinding={}",
        fromDate,
        toDate,
        trackingKey,
        requestBinding);

    final var inferredFrom = StringUtils.isBlank(fromDate) ?
        null :
        ZonedDateTime.parse(fromDate);
    final var inferredTo = StringUtils.isBlank(toDate) ?
        null :
        ZonedDateTime.parse(toDate);

    validateFromTo(inferredFrom, inferredTo);

    final var response = service.countWhatsAppRecord(
        requestBinding.productId(),
        trackingKey,
        inferredFrom,
        inferredTo);

    log.debug(
        "Get WhatsApp record count succeeded; {}",
        response);

    return response;
  }

  private void validateFromTo(
      ZonedDateTime inferredFrom,
      ZonedDateTime inferredTo) {
    if (inferredFrom == null && inferredTo == null) {
      return;
    }

    if (!inferredTo.isAfter(inferredFrom)) {
      log.debug(
          "Time range is invalid; fromDate: {} toDate: {}",
          inferredFrom,
          inferredTo);
      throw WhatsAppException.of(
          "Time range must be positive (toDate - fromDate > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenNow = Duration.between(ZonedDateTime.now(), inferredFrom);
    if (betweenNow.toDays() < -91) {
      log.debug(
          "Data before 90 days cannot be retrieved; fromDate : {} toDate: {};",
          inferredFrom,
          inferredTo);
      throw WhatsAppException.of(
          "Data before 90 days cannot be retrieved",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenRange = Duration.between(inferredFrom, inferredTo);
    if (Math.abs(betweenRange.toDays()) > 31) {
      log.debug(
          "Time range must be within 30 days; fromDate : {} toDate: {};",
          inferredFrom,
          inferredTo);
      throw WhatsAppException.of(
          "Time range must be within 30 days",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }
  }
}
