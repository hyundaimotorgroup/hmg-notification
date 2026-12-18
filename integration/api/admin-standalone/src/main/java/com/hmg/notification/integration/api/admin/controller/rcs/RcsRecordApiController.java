package com.hmg.notification.integration.api.admin.controller.rcs;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordSliceRequest;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordSliceResponse;
import com.hmg.notification.integration.api.admin.model.communication.rcs.record.GetRcsRecordUnmaskedSingleResponse;
import com.hmg.notification.integration.api.admin.service.RcsAdminApiService;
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
@RequestMapping("/api/v2/management/rcs/history")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER)
})
public class RcsRecordApiController {

  private final RcsAdminApiService service;

  @GetMapping("/records")
  public GetRcsRecordSliceResponse getRcsRecordSlice(
      @Valid @NotNull final GetRcsRecordSliceRequest params,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug(
        "GET /api/v2/management/rcs/history/records?{} requestBinding={}",
        params,
        requestBinding
    );

    final var inferredFrom = StringUtils.isBlank(params.fromDate()) ? null : ZonedDateTime.parse(params.fromDate());
    final var inferredTo = StringUtils.isBlank(params.toDate()) ? null : ZonedDateTime.parse(params.toDate());

    validateFromTo(inferredFrom, inferredTo);

    final var response = service.getRcsRecordSlice(
        requestBinding.productId(),
        requestBinding.sectors(),
        params,
        inferredFrom,
        inferredTo
    );

    log.debug("Get RCS record slice succeeded; {}", response);
    return response;
  }

  @GetMapping("/record-entries/{recordEntryId}/records/{recordNumber}")
  public GetRcsRecordUnmaskedSingleResponse getRcsRecord(
      @PathVariable("recordEntryId") @Uuid(message = "[Path Variable] {recordEntryId} must be UUID") final String recordEntryId,
      @PathVariable("recordNumber") final Long recordNumber,
      @RequestParam(value = "fromDate") @DateTime(message = "[Query Parameter] {fromDate} must be datetime") final String fromDate,
      @RequestParam(value = "toDate") @DateTime(message = "[Query Parameter] {toDate} must be datetime") final String toDate,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v2/management/rcs/history/record-entries/{}/records/{}?from={}&to={} requestBinding={}",
        recordEntryId, recordNumber, fromDate, toDate, requestBinding
    );

    final var inferredFrom = StringUtils.isBlank(fromDate) ? null : ZonedDateTime.parse(fromDate);
    final var inferredTo = StringUtils.isBlank(toDate) ? null : ZonedDateTime.parse(toDate);

    validateFromTo(inferredFrom, inferredTo);

    final var response = service.getRcsRecord(
        requestBinding.productId(),
        UUID.fromString(recordEntryId),
        recordNumber,
        inferredFrom,
        inferredTo
    );

    log.debug("Get RCS record succeeded; {}", response);

    return response;
  }

  @GetMapping("/record-count")
  public Long countRcsRecord(
      @RequestParam(value = "trackingKey", required = false) String trackingKey,
      @RequestParam(value = "fromDate") @DateTime(message = "[Query Parameter] {fromDate} must be datetime") final String fromDate,
      @RequestParam(value = "toDate") @DateTime(message = "[Query Parameter] {toDate} must be datetime") final String toDate,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding
  ) {
    log.debug(
        "GET /api/v2/management/rcs/history/record-count?trackingKey={}&fromDate={}&toDate{} requestBinding={}",
        fromDate,
        toDate,
        trackingKey,
        requestBinding
    );

    final var inferredFrom = StringUtils.isBlank(fromDate) ? null : ZonedDateTime.parse(fromDate);
    final var inferredTo = StringUtils.isBlank(toDate) ? null : ZonedDateTime.parse(toDate);

    validateFromTo(inferredFrom, inferredTo);

    final var response = service.countRcsRecord(
        requestBinding.productId(),
        trackingKey,
        inferredFrom,
        inferredTo
    );

    log.debug("GET RCS record count succeeded; {}", response);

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
          "Time range is invalid; from: {} to: {}",
          inferredFrom,
          inferredTo);
      throw RcsException.of(
          "Time range must be positive (to - from > 0)",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenNow = Duration.between(ZonedDateTime.now(), inferredFrom);
    if (betweenNow.toDays() < -91) {
      log.debug(
          "Data before 90 days cannot be retrieved; from : {} to: {};",
          inferredFrom,
          inferredTo);
      throw RcsException.of(
          "Data before 90 days cannot be retrieved",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }

    final var betweenRange = Duration.between(inferredFrom, inferredTo);
    if (Math.abs(betweenRange.toDays()) > 31) {
      log.debug(
          "Time range must be within 30 days; from : {} to: {};",
          inferredFrom,
          inferredTo);
      throw RcsException.of(
          "Time range must be within 30 days",
          ErrorType.TIME_RANGE_FROM_AFTER_TO_ERROR);
    }
  }
}
