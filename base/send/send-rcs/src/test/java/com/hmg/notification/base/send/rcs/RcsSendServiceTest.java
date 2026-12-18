package com.hmg.notification.base.send.rcs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordEntryResult;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.template.RcsTemplateService;
import com.hmg.notification.base.domain.rcs.template.model.dto.RcsTemplateDetailDto;
import com.hmg.notification.base.send.rcs.dto.VendorPayerDetailDto;
import com.hmg.notification.base.send.rcs.model.communication.RcsRecipientDto;
import com.hmg.notification.base.send.rcs.model.communication.RcsSendContext;
import com.hmg.notification.base.send.rcs.model.ticket.RcsBulkTicketDto;
import com.hmg.notification.base.send.rcs.model.ticket.RcsTicketDto;
import com.hmg.notification.infra.datasource.redis.IdempotencyRepository;
import com.hmg.notification.modules.csp.infobip.InfobipApiClient;
import com.hmg.notification.modules.csp.infobip.model.dto.RcsInfobipSendResponse;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class RcsSendServiceTest {

  private static final long RECORD_ID = 1L;
  private static final String CREDENTIAL_KEY = "cred-key";
  private static final String SENDER = "01012345678";
  private static final String RECIPIENT = "01099998888";

  private final RcsRecordService recordService = mock(RcsRecordService.class);
  private final RcsTemplateService templateService = mock(RcsTemplateService.class);
  private final InfobipApiClient infobipApiClient = mock(InfobipApiClient.class);
  private final KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
  private final IdempotencyRepository idempotencyRepository = mock(IdempotencyRepository.class);
  private final RcsSendService rcsSendService = new RcsSendService(recordService, templateService, infobipApiClient, kafkaTemplate, idempotencyRepository);

  @BeforeEach
  void setUp() {
    when(idempotencyRepository.tryAcquire(any(), any(), any())).thenReturn(true);
  }

  private static final VendorPayerResult VENDOR_PAYER = new VendorPayerDetailDto(
      0L,
      "Infobip EU Payer",
      VendorType.INFOBIP,
      List.of(NotificationType.RCS),
      "1234",
      List.of(ApplicationRegion.KR),
      List.of(VendorRegion.GLOBAL));

  // ── sendSingleMessage ────────────────────────────────────────────────────

  @Test
  void sendSingleMessage_formats_phone_and_sets_globalUniqueId_to_1() {
    // given
    final var application = mockApplication();
    final var template = mockTemplate();
    final var recordEntry = mockRecordEntry(UUID.randomUUID());
    final var savedRecord = mockRecordResult(RECORD_ID);

    when(templateService.getTemplate(any(), any())).thenReturn(template);
    when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
    when(recordService.createRecord(any())).thenReturn(savedRecord);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

    // when
    rcsSendService.sendSingleMessage(
        RcsSendContext.of(application, UUID.randomUUID(), "tracking-key"),
        RcsRecipientDto.of("+821012345678", "idempotency-key", Map.of()));

    // then
    verify(recordService).createRecord(argThat(d -> d.globalUniqueId() == 1L && d.countryCode() == 82));
  }

  @Test
  void sendSingleMessage_when_idempotency_key_is_duplicate() {
    // given
    final var application = mockApplication();
    final var template = mockTemplate();
    final var recordEntry = mockRecordEntry(UUID.randomUUID());
    final var savedRecord = mockRecordResult(RECORD_ID);
    final var failedRecord = mock(RcsRecordResult.class);
    when(failedRecord.status()).thenReturn(RcsRecordStatusType.REQUEST_FAILED);
    when(failedRecord.globalUniqueId()).thenReturn(1L);

    when(templateService.getTemplate(any(), any())).thenReturn(template);
    when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
    when(recordService.createRecord(any())).thenReturn(savedRecord);
    when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(failedRecord);
    when(idempotencyRepository.tryAcquire(any(), any(), any())).thenReturn(false);

    // when
    final var exception = Assertions.catchThrowableOfType(CommonNotificationException.class, () -> rcsSendService.sendSingleMessage(
        RcsSendContext.of(application, UUID.randomUUID(), "tracking-key"),
        RcsRecipientDto.of("+821012345678", "duplicate-key", Map.of())));

    // then
    verify(recordService, never()).createRecordEntry(any());
    verify(recordService, never()).createRecord(any());
    assertEquals(ErrorType.IDEMPOTENCY_DUPLICATE_REQUEST, exception.getErrorType());
  }

  @Test
  void sendSingleMessage_marks_record_as_failed_for_invalid_phone() {
    // given
    final var application = mockApplication();
    final var template = mockTemplate();
    final var recordEntry = mockRecordEntry(UUID.randomUUID());
    final var savedRecord = mockRecordResult(RECORD_ID);

    when(templateService.getTemplate(any(), any())).thenReturn(template);
    when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
    when(recordService.createRecord(any())).thenReturn(savedRecord);
    when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(savedRecord);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

    // when
    rcsSendService.sendSingleMessage(
        RcsSendContext.of(application, UUID.randomUUID(), "tracking-key"),
        RcsRecipientDto.of("invalid-number", "idempotency-key", Map.of()));

    // then
    verify(recordService).createRecord(argThat(d -> d.countryCode() == null));
    verify(recordService).updateRecordStatusAsRequestFailed(eq(savedRecord.recordId()), any());
  }

  // ── send (Infobip dispatch) ──────────────────────────────────────────────

  @Test
  void send_success() {
    // given
    final var rcsRecord = mockRcsRecord(RECORD_ID);
    final var response = mockSendResponse("bulk-id", "msg-id", RcsRecordStatusType.REQUEST_SUBMITTED, "0", "DELIVERED_TO_HANDSET", null);

    when(recordService.updateRecordStatusAsRequestSubmitting(RECORD_ID)).thenReturn(rcsRecord);
    when(infobipApiClient.sendRcsMessage(eq(CREDENTIAL_KEY), eq(SENDER), any(), eq(RECIPIENT))).thenReturn(response);

    // when
    rcsSendService.send(bulkTicket(defaultContent(), List.of(defaultTicket())));

    // then
    verify(recordService).updateRecordStatusAsRequestSubmitted(RECORD_ID, "bulk-id", "msg-id", "0", "DELIVERED_TO_HANDSET");
    verify(recordService, never()).updateRecordStatusAsRequestFailed(any(), any());
  }

  @Test
  void send_vendor_failure() {
    // given
    final var rcsRecord = mockRcsRecord(RECORD_ID);
    final var failedRecord = mockRcsRecord(RECORD_ID);
    final var response = mockSendResponse(null, null, RcsRecordStatusType.REQUEST_FAILED, "5", "UNDELIVERABLE", "벤더 오류");

    when(recordService.updateRecordStatusAsRequestSubmitting(RECORD_ID)).thenReturn(rcsRecord);
    when(infobipApiClient.sendRcsMessage(any(), any(), any(), any())).thenReturn(response);
    when(recordService.updateRecordStatusAsRequestFailed(RECORD_ID, "벤더 오류")).thenReturn(failedRecord);

    // when
    rcsSendService.send(bulkTicket(defaultContent(), List.of(defaultTicket())));

    // then
    verify(recordService).updateRecordStatusAsRequestFailed(RECORD_ID, "벤더 오류");
    verify(recordService, never()).updateRecordStatusAsRequestSubmitted(any(), any(), any(), any(), any());
    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()), eq(failedRecord));
  }

  @Test
  void send_rcs_exception() {
    // given
    final var rcsRecord = mockRcsRecord(RECORD_ID);

    when(recordService.updateRecordStatusAsRequestSubmitting(RECORD_ID)).thenReturn(rcsRecord);
    when(infobipApiClient.sendRcsMessage(any(), any(), any(), any()))
        .thenThrow(RcsException.of("벤더 오류", ErrorType.RCS_SEND_MESSAGE_VENDOR_FAILED));

    // when
    rcsSendService.send(bulkTicket(defaultContent(), List.of(defaultTicket())));

    // then
    verify(recordService).updateRecordStatusAsRequestFailed(eq(RECORD_ID), any());
    verify(recordService, never()).updateRecordStatusAsRequestSubmitted(any(), any(), any(), any(), any());
  }

  @Test
  void send_unexpected_exception() {
    // given
    final var rcsRecord = mockRcsRecord(RECORD_ID);

    when(recordService.updateRecordStatusAsRequestSubmitting(RECORD_ID)).thenReturn(rcsRecord);
    when(infobipApiClient.sendRcsMessage(any(), any(), any(), any()))
        .thenThrow(new RuntimeException("예기치 못한 오류"));

    // when
    rcsSendService.send(bulkTicket(defaultContent(), List.of(defaultTicket())));

    // then
    verify(recordService).updateRecordStatusAsRequestFailed(RECORD_ID, "예기치 못한 오류");
    verify(recordService, never()).updateRecordStatusAsRequestSubmitted(any(), any(), any(), any(), any());
  }

  @Test
  void send_empty_tickets() {
    // when
    rcsSendService.send(bulkTicket(defaultContent(), List.of()));

    // then
    verify(recordService, never()).updateRecordStatusAsRequestSubmitting(any());
    verify(infobipApiClient, never()).sendRcsMessage(any(), any(), any(), any());
  }

  @Test
  void send_null_parameters_uses_original_content() {
    // given
    final var ticket = RcsTicketDto.builder()
        .recordId(RECORD_ID).recipientNumber(RECIPIENT).parameters(null).build();
    final var rcsRecord = mockRcsRecord(RECORD_ID);
    final var response = mockSendResponse("bulk-id", "msg-id", RcsRecordStatusType.REQUEST_SUBMITTED, "0", "DELIVERED_TO_HANDSET", null);

    when(recordService.updateRecordStatusAsRequestSubmitting(RECORD_ID)).thenReturn(rcsRecord);
    when(infobipApiClient.sendRcsMessage(any(), any(), any(), any())).thenReturn(response);

    // when
    rcsSendService.send(bulkTicket(defaultContent(), List.of(ticket)));

    // then
    verify(recordService).updateRecordStatusAsRequestSubmitted(any(), any(), any(), any(), any());
  }

  // ── helpers ─────────────────────────────────────────────────────────────

  private RcsApplicationResult mockApplication() {
    final var application = mock(RcsApplicationResult.class);
    when(application.productId()).thenReturn(UUID.randomUUID());
    when(application.applicationId()).thenReturn(UUID.randomUUID());
    when(application.sender()).thenReturn(SENDER);
    when(application.vendorPayer()).thenReturn(VENDOR_PAYER);
    return application;
  }

  private RcsTemplateDetailDto mockTemplate() {
    final var template = mock(RcsTemplateDetailDto.class);
    when(template.id()).thenReturn(1L);
    when(template.entryId()).thenReturn(UUID.randomUUID());
    when(template.name()).thenReturn("test-template");
    when(template.content()).thenReturn(defaultContent());
    return template;
  }

  private RcsRecordEntryResult mockRecordEntry(final UUID entryId) {
    final var entry = mock(RcsRecordEntryResult.class);
    when(entry.entryId()).thenReturn(entryId);
    return entry;
  }

  private RcsRecordResult mockRecordResult(final long recordId) {
    final var result = mock(RcsRecordResult.class);
    when(result.recordId()).thenReturn(recordId);
    when(result.globalUniqueId()).thenReturn(1L);
    when(result.recipientNumber()).thenReturn("+821012345678");
    when(result.status()).thenReturn(RcsRecordStatusType.REQUEST_ACCEPTED);
    return result;
  }

  private RcsRecordResult mockRcsRecord(final long recordId) {
    final RcsRecordResult rcsRecord = mock(RcsRecordResult.class);
    when(rcsRecord.recordId()).thenReturn(recordId);
    return rcsRecord;
  }

  private RcsInfobipSendResponse mockSendResponse(
      final String bulkId,
      final String vendorMessageId,
      final RcsRecordStatusType status,
      final String vendorResultCode,
      final String vendorResultStatus,
      final String description) {
    return new RcsInfobipSendResponse(bulkId, vendorMessageId, status, vendorResultCode, vendorResultStatus, description);
  }

  private RcsContent defaultContent() {
    return RcsContent.builder().type(RcsContentType.TEXT.name()).text("안녕하세요 {{name}}님").build();
  }

  private RcsTicketDto defaultTicket() {
    return RcsTicketDto.builder()
        .recordId(RECORD_ID).recipientNumber(RECIPIENT).parameters(Map.of("name", "홍길동")).build();
  }

  private RcsBulkTicketDto bulkTicket(final RcsContent content, final List<RcsTicketDto> tickets) {
    return RcsBulkTicketDto.builder()
        .rcsContent(content).credentialKey(CREDENTIAL_KEY).sender(SENDER).tickets(tickets).build();
  }
}