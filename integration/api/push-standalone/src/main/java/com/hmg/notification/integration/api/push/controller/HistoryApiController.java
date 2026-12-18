package com.hmg.notification.integration.api.push.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.integration.api.push.model.communication.record.HistoryResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordHistoryUpdateResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordIdListRequest;
import com.hmg.notification.integration.api.push.model.communication.record.UnreadRecordsCountResponse;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.push.service.HistoryApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/push/history")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class HistoryApiController {

  private final HistoryApiService service;

  HistoryApiController(@NonNull final HistoryApiService historyApiService) {
    this.service = historyApiService;
  }

  @Tag(name = "history")
  @Operation(summary = "Get history list related to device")
  @GetMapping(produces = APPLICATION_JSON_VALUE)
  public List<HistoryResponse> getHistoryByToken(
      @RequestParam("deviceId") @Uuid(message = "[Query Parameter] {deviceId} must be UUID") @NotNull(message = "[Query Parameter] {deviceId} must be given") final String deviceId,
      @RequestParam(name = "tagQuery") final String tagQuery,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/push/history?deviceId={}&tagQuery={}; requestBinding={}",
        deviceId,
        tagQuery,
        requestBinding);

    var response = service.search(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId,
        tagQuery);

    log.debug("Search history of deviceId {} succeeded; {}", deviceId, response);

    return response;
  }

  //: Note : 02.17 파티셔닝 관련 논의로 인해 Swagger에서 제거하는것으로 논의함
//  @Tag(name = "history")
//  @Operation(summary = "Mark as read for the records", parameters = {
//      @Parameter(in = ParameterIn.HEADER, name = ApiKeyCheckFilter.X_HMG_NOTIFICATION_API_KEY_HEADER, required = true, schema = @Schema(type = "string")),
//      @Parameter(in = ParameterIn.HEADER, name = ApiKeyCheckFilter.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, required = true, schema = @Schema(type = "string"))})
  @PostMapping(produces = APPLICATION_JSON_VALUE, consumes = APPLICATION_JSON_VALUE +
                                                             ";charset=utf-8")
  public List<RecordHistoryUpdateResponse> readHistory(
      @RequestParam("deviceId") @Uuid(message = "[Query Parameter] {deviceId} must be UUID") @NotNull(message = "[Query Parameter] {deviceId} must be given") final String deviceId,
      @RequestBody @Valid final RecordIdListRequest body,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "POST /api/v1/push/history?deviceId={} requestBinding={} body={}",
        deviceId,
        requestBinding,
        body);

    final var response = service.markAsRead(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId,
        body.recordIds());

    log.debug("Read history of deviceId {} succeeded; {}", deviceId, response);

    return response;
  }

  @Tag(name = "history")
  @Operation(summary = "Count unread histories related to device")
  @GetMapping(value = "/badge-count", produces = APPLICATION_JSON_VALUE)
  public UnreadRecordsCountResponse countUnreadHistory(
      @RequestParam("deviceId") @Uuid(message = "[Query Parameter] {deviceId} must be UUID") @NotNull(message = "[Query Parameter] {deviceId} must be given") final String deviceId,
      @RequestParam(value = "from") @DateTime(message = "[Query Parameter] {from} must be datetime") final String from,
      @RequestParam(value = "to") @DateTime(message = "[Query Parameter] {to} must be datetime") final String to,
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding) {
    log.debug(
        "GET /api/v1/push/history/badge-count?deviceId={}&from={}&to={}; requestBinding={}",
        deviceId,
        from,
        to,
        requestBinding);
    var response = service.countUnread(
        requestBinding.applicationId(),
        requestBinding.sectors(),
        deviceId,
        from,
        to);

    log.debug(
        "Count unread history of deviceId {}; from {}; to {}; succeeded; {}",
        deviceId,
        from,
        to,
        response);

    return response;
  }
}
