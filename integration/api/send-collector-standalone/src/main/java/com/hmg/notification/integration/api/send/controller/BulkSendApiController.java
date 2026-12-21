package com.hmg.notification.integration.api.send.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.event.RecipientGroupSendEvent;
import com.hmg.notification.base.common.ticket.event.ScheduleEvent;
import com.hmg.notification.base.common.ticket.event.SendEvent;
import com.hmg.notification.base.common.ticket.event.SendEventTarget;
import com.hmg.notification.base.domain.send.email.EmailSendEventTarget;
import com.hmg.notification.base.domain.send.kakaotalk.KakaotalkSendEventTarget;
import com.hmg.notification.base.domain.send.push.PushSendEventTarget;
import com.hmg.notification.base.domain.send.sms.SmsSendEventTarget;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.send.model.communication.BulkResendResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRecipientGroupRequest;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRecipientGroupResponse;
import com.hmg.notification.integration.api.send.model.communication.BulkSendRequest;
import com.hmg.notification.integration.api.send.model.communication.BulkSendResponse;
import com.hmg.notification.integration.api.send.model.communication.email.BulkResendEmailRequest;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRecipientGroupRequest;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.email.BulkSendEmailRequest;
import com.hmg.notification.integration.api.send.model.communication.kakaotalk.BulkSendKakaotalkRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.kakaotalk.BulkSendKakaotalkRequest;
import com.hmg.notification.integration.api.send.model.communication.push.BulkResendPushRequest;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushRecipientGroupRequest;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushRecordResponse;
import com.hmg.notification.integration.api.send.model.communication.push.BulkSendPushRequest;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkResendSmsRequest;
import com.hmg.notification.integration.api.send.model.communication.sms.BulkSendSmsRecipientGroupRequest;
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
@Tag(name = "bulk-send")
@RequestMapping("/api/v1")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class BulkSendApiController {

  private final BulkSendApiService bulkSendApiService;
  private final Long collectorId;

  public BulkSendApiController(
      BulkSendApiService bulkSendApiService,
      @Qualifier("collectorId") Long collectorId) {
    this.bulkSendApiService = bulkSendApiService;
    this.collectorId = collectorId;
  }

  @Operation(summary = "Send bulk sms request")
  @PostMapping(value = "/sms/bulk-send", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendSmsRecordResponse>>> sendSms(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendSmsRequest body
  ) {
    log.debug("POST /api/v1/sms/bulk-send; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, body.billingKey(), now, body);
    final var scheduleEvent = extractScheduleEvent(recordEntryId, productId, applicationId, body.scheduledAt(), body);

    var schedulingMono = (body.isInitialSend() && body.scheduledAt() != null) ? bulkSendApiService.scheduleSend(scheduleEvent) : Mono.empty();

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .flatMap(schedulingMono::thenReturn)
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

  // TODO: Need to re-consider the path.
  @Operation(summary = "Resend bulk sms request")
  @PostMapping(value = "/sms/bulk-send/resend", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkResendResponse>> resendSms(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid final BulkResendSmsRequest body) {
    log.debug("POST /api/v1/sms/bulk-send/resend; requestBinding={} body={}", requestBinding, body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var resendEvent = body.toResendEvent(
        productId,
        applicationId,
        now);

    return ResponseEntity.ok(bulkSendApiService.resend(resendEvent)
        .map(newRecordId -> BulkResendResponse.builder()
            .recordId(newRecordId)
            .build()));
  }

  @Operation(summary = "Send bulk email request")
  @PostMapping(value = "/email/bulk-send", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendEmailRecordResponse>>> sendEmail(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendEmailRequest body
  ) {
    log.debug("POST /api/v1/email/bulk-send; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, null, now, body);
    final var scheduleEvent = extractScheduleEvent(recordEntryId, productId, applicationId, body.scheduledAt(), body);

    var schedulingMono = (body.isInitialSend() && body.scheduledAt() != null) ? bulkSendApiService.scheduleSend(scheduleEvent) : Mono.empty();

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .flatMap(schedulingMono::thenReturn)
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

  @Operation(summary = "Resend bulk email request")
  @PostMapping(value = "/email/bulk-send/resend", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkResendResponse>> resendEmail(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody @Valid final BulkResendEmailRequest body
  ) {
    log.debug("POST /api/v1/email/bulk-send/resend; requestBinding={} body={}", requestBinding, body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var resendEvent = body.toResendEvent(
        productId,
        applicationId,
        now
    );

    return ResponseEntity.ok(bulkSendApiService.resend(resendEvent)
        .map(newRecordId -> BulkResendResponse.builder()
            .recordId(newRecordId)
            .build()));
  }

  @Operation(summary = "Resend bulk push request")
  @PostMapping(value = "/push/bulk-send/resend", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkResendResponse>> resendPush(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody @Valid final BulkResendPushRequest body
  ) {
    log.debug("POST /api/v1/push/bulk-send/resend; requestBinding={} body={}", requestBinding, body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var resendEvent = body.toResendEvent(
        productId,
        applicationId,
        now
    );

    return ResponseEntity.ok(bulkSendApiService.resend(resendEvent)
        .map(newRecordId -> BulkResendResponse.builder()
            .recordId(newRecordId)
            .build()));
  }


  @Operation(summary = "Send bulk kakaotalk request")
  @PostMapping(value = "/kakaotalk/bulk-send", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendKakaotalkRecordResponse>>> sendKakaotalk(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendKakaotalkRequest body
  ) {
    log.debug("POST /api/v1/kakaotalk/bulk-send; requestBinding={} body={}", requestBinding, body);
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

  @Operation(summary = "Send bulk push by request")
  @PostMapping(value = "/push/bulk-send", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendResponse<BulkSendPushRecordResponse>>> sendPush(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendPushRequest body
  ) {
    log.debug("POST /api/v1/push/bulk-send; requestBinding={} body={}", requestBinding, body);
    final var recordEntryId = extractRecordEntryId(body);
    final var now = ZonedDateTime.now();
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    final var sendEvent = extractSendEvent(productId, applicationId, recordEntryId, now, body);
    final var sendEventTargets = extractSendEventTargets(productId, applicationId, recordEntryId, null, now, body);
    final var scheduleEvent = extractScheduleEvent(recordEntryId, productId, applicationId, body.scheduledAt(), body);

    var schedulingMono = (body.isInitialSend() && body.scheduledAt() != null) ? bulkSendApiService.scheduleSend(scheduleEvent) : Mono.empty();

    return ResponseEntity.ok(
        sendInternal(sendEvent, sendEventTargets, body.isInitialSend(), body.isContinuousSend())
            .flatMap(schedulingMono::thenReturn)
            .map(accepted -> {
              var bulkSendRecordResponses = sendEventTargets.stream()
                  .map(sendEventTarget -> body.toBulkSendRecordResponse((PushSendEventTarget) sendEventTarget))
                  .map(bulkSendRecordResponse -> (BulkSendPushRecordResponse) bulkSendRecordResponse)
                  .toList();
              return BulkSendResponse.<BulkSendPushRecordResponse>builder()
                  .recordId(recordEntryId)
                  .accepted(accepted)
                  .rejected(sendEventTargets.size() - accepted)
                  .records(bulkSendRecordResponses)
                  .build();
            })
    );
  }

  @Operation(summary = "Send bulk sms by recipient group")
  @PostMapping(value = "/sms/bulk-send/recipient-group", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendRecipientGroupResponse>> sendSmsByRecipientGroup(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendSmsRecipientGroupRequest request
  ) {
    var recordEntryId = UUID.randomUUID();
    log.debug("POST /api/v1/sms/bulk-send/recipient-group; request={}", request);
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();

    return sendByGroupId(request, productId, applicationId, recordEntryId);
  }

  @Operation(summary = "Send bulk email by recipient group")
  @PostMapping(value = "/email/bulk-send/recipient-group", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendRecipientGroupResponse>> sendEmailByRecipientGroup(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendEmailRecipientGroupRequest request
  ) {
    log.debug("POST /api/v1/email/bulk-send/recipient-group; request={}", request);
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();
    final var recordEntryId = UUID.randomUUID();

    return sendByGroupId(request, productId, applicationId, recordEntryId);
  }

  @Operation(summary = "Send bulk push by recipient group")
  @PostMapping(value = "/push/bulk-send/recipient-group", produces = APPLICATION_JSON_VALUE)
  public ResponseEntity<Mono<BulkSendRecipientGroupResponse>> sendPushByRecipientGroup(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @RequestBody @Valid BulkSendPushRecipientGroupRequest request
  ) {
    log.debug("POST /api/v1/push/bulk-send/recipient-group; reqeust={}", request);
    final var productId = requestBinding.productId();
    final var applicationId = requestBinding.applicationId();
    final var recordEntryId = UUID.randomUUID();

    return sendByGroupId(request, productId, applicationId, recordEntryId);
  }

  private ResponseEntity<Mono<BulkSendRecipientGroupResponse>> sendByGroupId(
      final BulkSendRecipientGroupRequest request,
      final UUID productId,
      final UUID applicationId,
      final UUID recordEntryId) {
    final var recipientGroupSendEvent = extractRecipientGroupSendEvent(
        productId,
        applicationId,
        recordEntryId,
        ZonedDateTime.now(),
        request);
    final var scheduleEvent = extractScheduleEvent(recordEntryId, productId, applicationId, request.scheduledAt(),
        request);

    var schedulingMono = (request.scheduledAt() != null) ? bulkSendApiService.scheduleSend(scheduleEvent) : Mono.empty();

    return ResponseEntity.ok(
        bulkSendApiService.recipientGroupSend(recipientGroupSendEvent)
            .flatMap(schedulingMono::thenReturn)
            .map(recordId -> BulkSendRecipientGroupResponse
                .builder()
                .recordId(recordId)
                .build())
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

  private ScheduleEvent extractScheduleEvent(
      UUID recordEntryId,
      UUID productId,
      UUID applicationId,
      String scheduledAt,
      BulkSendRequest<? extends SendEventTarget> body) {
    return body.toScheduleEvent(
        recordEntryId,
        productId,
        applicationId,
        body.templateId(),
        scheduledAt != null ? ZonedDateTime.parse(scheduledAt) : null
    );
  }

  private ScheduleEvent extractScheduleEvent(
      UUID recordEntryId,
      UUID productId,
      UUID applicationId,
      String scheduledAt,
      BulkSendRecipientGroupRequest body
  ) {
    return body.toScheduleEvent(
        recordEntryId,
        productId,
        applicationId,
        scheduledAt != null ? ZonedDateTime.parse(scheduledAt) : null
    );
  }

  private RecipientGroupSendEvent extractRecipientGroupSendEvent(
      UUID productId,
      UUID applicationId,
      UUID recordEntryId,
      ZonedDateTime publishedAt,
      BulkSendRecipientGroupRequest body) {
    return body.toEvent(productId, applicationId, recordEntryId, publishedAt);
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
