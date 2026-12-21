package com.hmg.notification.integration.api.send.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.domain.send.email.EmailSendEventTarget;
import com.hmg.notification.base.domain.send.kakaotalk.KakaotalkSendEventTarget;
import com.hmg.notification.base.domain.send.push.PushDeviceIdSendEventTarget;
import com.hmg.notification.base.domain.send.push.PushUserIdSendEventTarget;
import com.hmg.notification.base.domain.send.sms.SmsSendEventTarget;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.send.model.communication.BulkResendResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRequest;
import com.hmg.notification.integration.api.send.model.communication.BulkSendResponse;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRequest;
import com.hmg.notification.integration.api.send.model.communication.kakaotalk.BulkSendKakaotalkRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.kakaotalk.BulkSendKakaotalkRequest;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushDeviceIdRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushDeviceIdRequest;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushUserIdRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushUserIdRequest;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkResendSmsRequest;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkSendSmsRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkSendSmsRequest;
import com.hmg.notification.integration.api.send.service.BulkSendApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@Tag(name = "bulk-send(deprecated)")
@Deprecated
@RequestMapping("/api/v1/bulk-send")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class LegacyBulkSendApiController {

  private final BulkSendApiService bulkSendApiService;
  private final Long collectorId;

  public LegacyBulkSendApiController(
      BulkSendApiService bulkSendApiService,
      @Qualifier("collectorId") Long collectorId) {
    this.bulkSendApiService = bulkSendApiService;
    this.collectorId = collectorId;
  }

  @Operation(summary = "Send bulk sms request")
  @PostMapping(value = "/sms", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendSmsRecordResponse>>> sendSms(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendSmsRequest body
  ) {
    log.debug("POST /api/v1/bulk-send/sms; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, body.billingKey(), now, body);

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .map(accepted -> {
              var bulkSendRecordResponses = sendEventTargets.stream()
                  .map(sendEventTarget -> body.toBulkSendRecordResponse((SmsSendEventTarget) sendEventTarget))
                  .map(bulkSendRecordResponse -> (BulkSendSmsRecordResponse) bulkSendRecordResponse)
                  .toList();
              return BulkSendResponse.<BulkSendSmsRecordResponse>builder()
                  .recordId(recordEntryId)
                  .accepted(accepted)
                  .rejected(sendEventTargets.size() - accepted)
                  .records(bulkSendRecordResponses)
                  .build();
            })
    );
  }


  @Operation(summary = "Resend bulk sms request")
  @PostMapping(value = "/sms/resend", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkResendResponse>> resendSms(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid final BulkResendSmsRequest body) {
    log.debug("POST /api/v1/bulk-send/sms/resend; requestBinding={} body={}", requestBinding, body);
    final var now = ZonedDateTime.now();
    final var resendEvent = body.toResendEvent(
        requestBinding.productId(),
        requestBinding.applicationId(),
        now);

    return ResponseEntity.ok(bulkSendApiService.resend(resendEvent)
        .map(newRecordId -> BulkResendResponse.builder()
            .recordId(newRecordId)
            .build()));
  }

  @Operation(summary = "Send bulk email request")
  @PostMapping(value = "/email", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendEmailRecordResponse>>> sendEmail(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendEmailRequest body
  ) {
    log.debug("POST /api/v1/bulk-send/email; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, null, now, body);

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .map(accepted -> {
              var bulkSendRecordResponses = sendEventTargets.stream()
                  .map(sendEventTarget -> body.toBulkSendRecordResponse((EmailSendEventTarget) sendEventTarget))
                  .map(bulkSendRecordResponse -> (BulkSendEmailRecordResponse) bulkSendRecordResponse)
                  .toList();
              return BulkSendResponse.<BulkSendEmailRecordResponse>builder()
                  .recordId(recordEntryId)
                  .accepted(accepted)
                  .rejected(sendEventTargets.size() - accepted)
                  .records(bulkSendRecordResponses)
                  .build();
            })
    );
  }

  @Operation(summary = "Send bulk kakaotalk request")
  @PostMapping(value = "/kakaotalk", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendKakaotalkRecordResponse>>> sendKakaotalk(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendKakaotalkRequest body
  ) {
    log.debug("POST /api/v1/bulk-send/kakaotalk; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, null, now, body);

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .map(accepted -> {
              var bulkSendRecordResponses = sendEventTargets.stream()
                  .map(sendEventTarget -> body.toBulkSendRecordResponse((KakaotalkSendEventTarget) sendEventTarget))
                  .map(bulkSendRecordResponse -> (BulkSendKakaotalkRecordResponse) bulkSendRecordResponse)
                  .toList();
              return BulkSendResponse.<BulkSendKakaotalkRecordResponse>builder()
                  .recordId(recordEntryId)
                  .accepted(accepted)
                  .rejected(sendEventTargets.size() - accepted)
                  .records(bulkSendRecordResponses)
                  .build();
            })
    );
  }

  @Operation(summary = "Send bulk push by user request")
  @PostMapping(value = "/push/users", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendPushUserIdRecordResponse>>> sendPushByUser(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendPushUserIdRequest body
  ) {
    log.debug("POST /api/v1/bulk-send/push/users; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, null, now, body);

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .map(accepted -> {
              var bulkSendRecordResponses = sendEventTargets.stream()
                  .map(sendEventTarget -> body.toBulkSendRecordResponse((PushUserIdSendEventTarget) sendEventTarget))
                  .map(bulkSendRecordResponse -> (BulkSendPushUserIdRecordResponse) bulkSendRecordResponse)
                  .toList();
              return BulkSendResponse.<BulkSendPushUserIdRecordResponse>builder()
                  .recordId(recordEntryId)
                  .accepted(accepted)
                  .rejected(sendEventTargets.size() - accepted)
                  .records(bulkSendRecordResponses)
                  .build();
            })
    );
  }

  @Operation(summary = "Send bulk push by device request")
  @PostMapping(value = "/push/devices", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendPushDeviceIdRecordResponse>>> sendPushByDevice(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendPushDeviceIdRequest body
  ) {
    log.debug("POST /api/v1/bulk-send/push/devices; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, null, now, body);

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .map(accepted -> {
              var bulkSendRecordResponses = sendEventTargets.stream()
                  .map(sendEventTarget -> body.toBulkSendRecordResponse((PushDeviceIdSendEventTarget) sendEventTarget))
                  .map(bulkSendRecordResponse -> (BulkSendPushDeviceIdRecordResponse) bulkSendRecordResponse)
                  .toList();
              return BulkSendResponse.<BulkSendPushDeviceIdRecordResponse>builder()
                  .recordId(recordEntryId)
                  .accepted(accepted)
                  .rejected(sendEventTargets.size() - accepted)
                  .records(bulkSendRecordResponses)
                  .build();
            })
    );
  }

  private UUID extractRecordEntryId(BulkSendRequest<? extends SendEventTarget> body) {
    if (body.isInitialSend()) {
      return UUID.randomUUID();
    } else if (body.isContinuousSend()) {
      return UUID.fromString(body.recordId());
    } else {
      throw BulkSendException.of("Invalid bulk send request body", ErrorType.BULK_SEND_TYPE_ERROR);
    }
  }

  private SendEvent extractSendEvent(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      ZonedDateTime publishedAt,
      BulkSendRequest<? extends SendEventTarget> body) {
    return body.toSendEvent(
        productId,
        applicationId,
        recordEntryId,
        publishedAt);
  }

  private List<SendEventTarget> extractSendEventTargets(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      String billingKey,
      ZonedDateTime requestedAt,
      BulkSendRequest<? extends SendEventTarget> body) {
    return body.toSendEventTargets(
        productId,
        applicationId,
        recordEntryId,
        billingKey,
        collectorId,
        bulkSendApiService.getLastSequenceAndIncrement(recordEntryId, body.recipients().size()),
        requestedAt);
  }

  private Mono<Long> sendInternal(SendEvent sendEvent, List<SendEventTarget> sendEventTargets, boolean initialSend, boolean continuousSend) {
    if (initialSend) {
      return bulkSendApiService.initialSend(sendEvent, sendEventTargets);
    } else if (continuousSend) {
      return bulkSendApiService.continuousSend(sendEvent, sendEventTargets);
    } else {
      throw BulkSendException.of("Invalid bulk send request body", ErrorType.BULK_SEND_TYPE_ERROR);
    }
  }
}
