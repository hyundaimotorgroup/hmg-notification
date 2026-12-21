package com.hmg.notification.base.send.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.whatsapp.WhatsAppApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppMessageMode;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTargetType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordEntryResult;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.model.template.WhatsAppTemplatePayloadResult;
import com.hmg.notification.base.common.error.CommonNotificationException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.domain.whatsapp.record.WhatsAppRecordService;
import com.hmg.notification.base.domain.whatsapp.schedule.WhatsAppScheduleService;
import com.hmg.notification.base.domain.whatsapp.template.WhatsAppTemplateService;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppBulkSendSchedule;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppRecipientDto;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppSendContext;
import com.hmg.notification.base.send.whatsapp.model.dto.VendorPayerDetailDto;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppBulkTicketDto;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppTicketDto;
import com.hmg.notification.infra.datasource.redis.IdempotencyRepository;
import com.hmg.notification.modules.csp.infobip.InfobipApiClient;
import com.hmg.notification.modules.csp.infobip.model.dto.WhatsAppInfobipSendResponse;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class WhatsAppSendServiceTest {

    private final GlobalUniqueIdGeneratorService globalUniqueIdGeneratorService = mock(GlobalUniqueIdGeneratorService.class);
    private final WhatsAppRecordService recordService = mock(WhatsAppRecordService.class);
    private final WhatsAppScheduleService scheduleService = mock(WhatsAppScheduleService.class);
    private final WhatsAppTemplateService templateService = mock(WhatsAppTemplateService.class);
    private final InfobipApiClient infobipApiClient = mock(InfobipApiClient.class);
    private final KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
    private final IdempotencyRepository idempotencyRepository = mock(IdempotencyRepository.class);

    private final WhatsAppSendService sendService = new WhatsAppSendService(
        globalUniqueIdGeneratorService, recordService, scheduleService, templateService, infobipApiClient, kafkaTemplate, idempotencyRepository);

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

    @Test
    void sendSingleMessage_sets_globalUniqueId_to_1_and_formats_phone() {
        final var application = mockApplication();
        final var template = mockTemplate();
        final var recordEntry = mockRecordEntry(UUID.randomUUID());
        final var savedRecord = mockRecordResult(1L);

        when(templateService.getTemplate(any(), any(), any(), any())).thenReturn(template);
        when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
        when(recordService.createRecord(any())).thenReturn(savedRecord);
        when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

        sendService.sendSingleMessage(
            WhatsAppSendContext.of(application, UUID.randomUUID(), WhatsAppTemplateLanguage.EN, "tracking-key"),
            WhatsAppRecipientDto.of("+821012345678", "idempotency-key", null));

        verify(globalUniqueIdGeneratorService, never()).getAndIncreaseGlobalUniqueId(any(), any());
        verify(recordService).createRecord(argThat(d -> d.globalUniqueId() == 1L && d.countryCode() == 82));
    }

    @Test
    void sendBulkInitialMessage_fetches_globalUniqueId_for_bulk_send() {
        final var entryId = UUID.randomUUID();
        final var application = mockApplication();
        final var template = mockTemplate();
        final var recordEntry = mockRecordEntry(entryId);
        final var savedRecord = mockRecordResult(42L);

        when(templateService.getTemplate(any(), any(), any(), any())).thenReturn(template);
        when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
        when(globalUniqueIdGeneratorService.getAndIncreaseGlobalUniqueId(NotificationType.WHATSAPP, entryId)).thenReturn(42L);
        when(recordService.createRecord(any())).thenReturn(savedRecord);
        when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

        final var recipient = WhatsAppRecipientDto.of("+821012345678", "idempotency-key", null);
        final var schedule = WhatsAppBulkSendSchedule.of(ZonedDateTime.now().plusDays(1), ZonedDateTime.now().plusDays(1), null);
        sendService.sendBulkInitialMessage(
            WhatsAppSendContext.of(application, UUID.randomUUID(), WhatsAppTemplateLanguage.EN, "tracking-key"),
            schedule, List.of(recipient));

        verify(globalUniqueIdGeneratorService).getAndIncreaseGlobalUniqueId(NotificationType.WHATSAPP, entryId);
        verify(recordService).createRecord(argThat(d -> d.globalUniqueId() == 42L && d.countryCode() == 82));
    }

    @Test
    void sendSingleMessage_marks_record_as_failed_for_invalid_phone() {
        final var application = mockApplication();
        final var template = mockTemplate();
        final var recordEntry = mockRecordEntry(UUID.randomUUID());
        final var savedRecord = mockRecordResult(1L);
        final var failedRecord = mockFailedRecordResult();

        when(templateService.getTemplate(any(), any(), any(), any())).thenReturn(template);
        when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
        when(recordService.createRecord(any())).thenReturn(savedRecord);
        when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(failedRecord);
        when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));

        sendService.sendSingleMessage(
            WhatsAppSendContext.of(application, UUID.randomUUID(), WhatsAppTemplateLanguage.EN, "tracking-key"),
            WhatsAppRecipientDto.of("invalid-number", "idempotency-key", null));

        verify(recordService).createRecord(argThat(d -> d.countryCode() == null));
        verify(recordService).updateRecordStatusAsRequestFailed(eq(savedRecord.recordId()), any());
    }

    @Test
    void sendSingleMessage_throws_exception_when_idempotency_key_is_duplicate() {
        final var application = mockApplication();
        final var template = mockTemplate();

        when(templateService.getTemplate(any(), any(), any(), any())).thenReturn(template);
        when(idempotencyRepository.tryAcquire(any(), any(), any())).thenReturn(false);

        // when
        final var exception = Assertions.catchThrowableOfType(CommonNotificationException.class, () -> sendService.sendSingleMessage(
            WhatsAppSendContext.of(application, UUID.randomUUID(), WhatsAppTemplateLanguage.EN, "tracking-key"),
            WhatsAppRecipientDto.of("+821012345678", "duplicate-key", null)));

        // then
        verify(recordService, never()).createRecordEntry(any());
        verify(recordService, never()).createRecord(any());
        assertEquals(ErrorType.IDEMPOTENCY_DUPLICATE_REQUEST, exception.getErrorType());
    }

    @Test
    void sendBulkInitialMessage_skips_duplicate_recipients_and_processes_others() {
        final var entryId = UUID.randomUUID();
        final var application = mockApplication();
        final var template = mockTemplate();
        final var recordEntry = mockRecordEntry(entryId);
        final var savedRecord = mockRecordResult(1L);

        when(templateService.getTemplate(any(), any(), any(), any())).thenReturn(template);
        when(recordService.createRecordEntry(any())).thenReturn(recordEntry);
        when(globalUniqueIdGeneratorService.getAndIncreaseGlobalUniqueId(any(), any())).thenReturn(1L);
        when(recordService.createRecord(any())).thenReturn(savedRecord);
        when(kafkaTemplate.send(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));
        when(idempotencyRepository.tryAcquire(any(), any(), eq("duplicate-key"))).thenReturn(false);

        final var schedule = WhatsAppBulkSendSchedule.of(ZonedDateTime.now().plusDays(1), ZonedDateTime.now().plusDays(1), null);
        final var result = sendService.sendBulkInitialMessage(
            WhatsAppSendContext.of(application, UUID.randomUUID(), WhatsAppTemplateLanguage.EN, "tracking-key"),
            schedule,
            List.of(
                WhatsAppRecipientDto.of("+821012345678", "normal-key", null),
                WhatsAppRecipientDto.of("+821087654321", "duplicate-key", null)));

        verify(recordService).createRecord(any());   // 정상 수신자 1건만 처리
        assertThat(result.tickets()).hasSize(1);
    }

    @Test
    void send_vendor_returns_submitted_status() {
        final var submittingRecord = mockRecordResult(1L);

        when(recordService.updateRecordStatusAsRequestSubmitting(any())).thenReturn(submittingRecord);
        final var sendResponse = new WhatsAppInfobipSendResponse("bulk-001", "msg-001", 1, WhatsAppRecordStatusType.REQUEST_SUBMITTED, "0", "OK", null);
        when(infobipApiClient.sendWhatsAppMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);

        sendService.send(bulkTicket());

        verify(recordService).updateRecordStatusAsRequestSubmitted(eq(submittingRecord.recordId()), any(), any(), any(), any());
        verify(recordService, never()).updateRecordStatusAsRequestFailed(any(), any());
    }

    @Test
    void send_vendor_returns_failed_status() {
        final var submittingRecord = mockRecordResult(1L);
        final var failedRecord = mockFailedRecordResult();

        when(recordService.updateRecordStatusAsRequestSubmitting(any())).thenReturn(submittingRecord);
        when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(failedRecord);
        final var sendResponse = new WhatsAppInfobipSendResponse(null, null, 1, WhatsAppRecordStatusType.REQUEST_FAILED, "5", "REJECTED", "rejected by vendor");
        when(infobipApiClient.sendWhatsAppMessage(any(), any(), any(), any(), any(), any())).thenReturn(sendResponse);

        sendService.send(bulkTicket());

        verify(recordService).updateRecordStatusAsRequestFailed(eq(submittingRecord.recordId()), eq("rejected by vendor"));
        verify(kafkaTemplate).send(anyString(), any());
    }

    @Test
    void send_infobip_throws_exception() {
        final var submittingRecord = mockRecordResult(1L);
        final var failedRecord = mockFailedRecordResult();

        when(recordService.updateRecordStatusAsRequestSubmitting(any())).thenReturn(submittingRecord);
        when(recordService.updateRecordStatusAsRequestFailed(any(), any())).thenReturn(failedRecord);
        when(infobipApiClient.sendWhatsAppMessage(any(), any(), any(), any(), any(), any()))
            .thenThrow(WhatsAppException.of(ErrorType.WHATSAPP_SEND_TEMPLATE_MESSAGE_VENDOR_FAILED));

        sendService.send(bulkTicket());

        verify(recordService).updateRecordStatusAsRequestFailed(eq(submittingRecord.recordId()), any());
        verify(kafkaTemplate, never()).send(anyString(), any());
    }

    private WhatsAppApplicationResult mockApplication() {
        final var application = mock(WhatsAppApplicationResult.class);
        when(application.productId()).thenReturn(UUID.randomUUID());
        when(application.applicationId()).thenReturn(UUID.randomUUID());
        when(application.vendorPayer()).thenReturn(VENDOR_PAYER);
        when(application.sender()).thenReturn("+8201099998888");
        return application;
    }

    private WhatsAppTemplatePayloadResult mockTemplate() {
        final var template = mock(WhatsAppTemplatePayloadResult.class);
        when(template.entryId()).thenReturn(UUID.randomUUID());
        when(template.name()).thenReturn("test-template");
        when(template.language()).thenReturn(WhatsAppTemplateLanguage.EN);
        return template;
    }

    private WhatsAppRecordEntryResult mockRecordEntry(final UUID entryId) {
        final var entry = mock(WhatsAppRecordEntryResult.class);
        when(entry.entryId()).thenReturn(entryId);
        when(entry.requestClosedAt()).thenReturn(ZonedDateTime.now().plusDays(1));
        when(entry.submitClosedAt()).thenReturn(ZonedDateTime.now().plusDays(1));
        when(entry.scheduledAt()).thenReturn(null);
        when(entry.trackingKey()).thenReturn("tracking-key");
        return entry;
    }

    private WhatsAppBulkTicketDto bulkTicket() {
        final var ticket = WhatsAppTicketDto.builder()
            .recordId(100L)
            .globalUniqueId(1L)
            .recipientNumber("+821012345678")
            .countryCode(82)
            .build();
        return WhatsAppBulkTicketDto.builder()
            .productId(UUID.randomUUID())
            .applicationId(UUID.randomUUID())
            .entryId(UUID.randomUUID())
            .templateId(UUID.randomUUID())
            .templateName("test-template")
            .language(WhatsAppTemplateLanguage.EN)
            .credentialKey("test-credential")
            .senderNumber("+8201099998888")
            .vendorTarget(WhatsAppTargetType.INFOBIP)
            .messageMode(WhatsAppMessageMode.TEMPLATE)
            .sendType(SendType.SINGLE)
            .dlqStepType(DlqStepType.INITIAL)
            .tickets(List.of(ticket))
            .build();
    }

    private WhatsAppRecordResult mockRecordResult(final long globalUniqueId) {
        final var result = mock(WhatsAppRecordResult.class);
        when(result.recordId()).thenReturn(100L);
        when(result.globalUniqueId()).thenReturn(globalUniqueId);
        when(result.status()).thenReturn(WhatsAppRecordStatusType.REQUEST_ACCEPTED);
        return result;
    }

    private WhatsAppRecordResult mockFailedRecordResult() {
        final var result = mock(WhatsAppRecordResult.class);
        when(result.recordId()).thenReturn(100L);
        when(result.globalUniqueId()).thenReturn(1L);
        when(result.status()).thenReturn(WhatsAppRecordStatusType.REQUEST_FAILED);
        return result;
    }
}