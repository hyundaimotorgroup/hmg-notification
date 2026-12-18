package com.hmg.notification.integration.consumer.sms.service;

import static com.hmg.notification.integration.consumer.sms.service.SmsNotifierService.BULK_SUBMIT_CLOSED_EXCEPTION;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.notifier.DynamicForkJoinPoolManager;
import com.hmg.notification.backends.sms.NhnSmsClient;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.backends.sms.model.nhn.SendResponse;
import com.hmg.notification.backends.sms.model.nhn.SendSmsRequest;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.ticket.ticket.sms.SmsScheduleTicket;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.domain.admin.applications.sms.model.dto.SmsApplicationDetailDto;
import com.hmg.notification.base.domain.notifier.SendMetadataService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.schedule.SmsScheduleService;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class SmsNotifierServiceTest {

  private final AdminService adminService;
  private final SmsService smsService;
  private final SmsRecordService recordService;
  private final SmsScheduleService smsScheduleService;
  private final SendMetadataService sendMetadataService;
  private final NhnSmsClient nhnSmsClient;
  private final DynamicForkJoinPoolManager dynamicForkJoinPoolManager;
  private final SmsNotifierService smsNotifierService;

  SmsNotifierServiceTest() {
    this.adminService = mock(AdminService.class);
    this.smsService = mock(SmsService.class);
    this.recordService = mock(SmsRecordService.class);
    this.smsScheduleService = mock(SmsScheduleService.class);
    this.sendMetadataService = mock(SendMetadataService.class);
    this.nhnSmsClient = mock(NhnSmsClient.class);
    this.dynamicForkJoinPoolManager = mock(DynamicForkJoinPoolManager.class);
    this.smsNotifierService = new SmsNotifierService(adminService, smsService, sendMetadataService, recordService, smsScheduleService, nhnSmsClient, dynamicForkJoinPoolManager);
  }

  @Test
  void sendScheduled() {
    var smsRecord = SmsRecordDetailDto.builder()
        .type(SmsType.SMS)
        .productId(UUID.randomUUID())
        .senderNumber("0806006000")
        .recipientNumber("01012341234")
        .body("body")
        .billingKey("billingKey")
        .build();
    var response = new SendResponse(
        new SendResponse.SendData(
            "mock-request-id",
            "2",
            "mock-sender-grouping-key",
            List.of(new SendResponse.SendData.SendResult(
                "01012345678",
                0,
                "success",
                0L,
                ""))
        )
    );
    var billingKey = smsRecord.productId().toString() + ":" + smsRecord.billingKey();

    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().plusDays(1));
    when(adminService.createCspBillingKey(smsRecord.productId(), smsRecord.billingKey())).thenReturn(billingKey);
    when(nhnSmsClient.sendSms(any(), eq(false))).thenReturn(response);

    var result = smsNotifierService.sendRecord(smsRecord);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);
    Assertions.assertThat(result.failedReason()).isNull();
    Assertions.assertThat(result.ableToResend()).isFalse();
    Assertions.assertThat(result.identifier().requestId()).isEqualTo(response.data().requestId());
    Assertions.assertThat(result.identifier().recipientSeq()).isEqualTo(response.data().sendResultList().get(0).recipientSeq());

    ArgumentCaptor<SendSmsRequest> captor = ArgumentCaptor.forClass(SendSmsRequest.class);

    verify(nhnSmsClient, times(1)).sendSms(captor.capture(), eq(false));
    SendSmsRequest request = captor.getValue();

    Assertions.assertThat(request.sendNo()).isEqualTo(smsRecord.senderNumber());
    Assertions.assertThat(request.recipientList().get(0).internationalRecipientNo()).isEqualTo(smsRecord.recipientNumber());
    Assertions.assertThat(request.senderGroupingKey()).isEqualTo(billingKey);
    Assertions.assertThat(request.body()).isEqualTo(smsRecord.body());
  }

  @Test
  void sendScheduleTicket() {
    var ticket = SmsScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();
    var smsRecord = SmsRecordDetailDto.builder()
        .type(SmsType.SMS)
        .productId(UUID.randomUUID())
        .senderNumber("0806006000")
        .recipientNumber("01012341234")
        .body("body")
        .billingKey("billingKey")
        .build();
    var response = new SendResponse(
        new SendResponse.SendData(
            "mock-request-id",
            "2",
            "mock-sender-grouping-key",
            List.of(new SendResponse.SendData.SendResult(
                "01012345678",
                0,
                "success",
                0L,
                ""))
        )
    );
    var billingKey = smsRecord.productId().toString() + ":" + smsRecord.billingKey();

    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().plusDays(1));
    when(adminService.createCspBillingKey(smsRecord.productId(), smsRecord.billingKey())).thenReturn(billingKey);
    when(recordService.getRecord(any(), any())).thenReturn(smsRecord);
    when(recordService.updateSmsRecordStatus(anyInt(), any(), any())).thenReturn(1);
    when(nhnSmsClient.sendSms(any(), eq(false))).thenReturn(response);

    var result = smsNotifierService.sendScheduleTicket(ticket);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_SUBMITTED);
    Assertions.assertThat(result.failedReason()).isNull();
    Assertions.assertThat(result.ableToResend()).isFalse();
    Assertions.assertThat(result.identifier().requestId()).isEqualTo(response.data().requestId());
    Assertions.assertThat(result.identifier().recipientSeq()).isEqualTo(response.data().sendResultList().get(0).recipientSeq());

    ArgumentCaptor<SendSmsRequest> captor = ArgumentCaptor.forClass(SendSmsRequest.class);

    verify(nhnSmsClient, times(1)).sendSms(captor.capture(), eq(false));
    SendSmsRequest request = captor.getValue();

    Assertions.assertThat(request.sendNo()).isEqualTo(smsRecord.senderNumber());
    Assertions.assertThat(request.recipientList().get(0).internationalRecipientNo()).isEqualTo(smsRecord.recipientNumber());
    Assertions.assertThat(request.senderGroupingKey()).isEqualTo(billingKey);
    Assertions.assertThat(request.body()).isEqualTo(smsRecord.body());
  }

  @Test
  @DisplayName("submitClosedAt 이후에 발송한 경우")
  void sendScheduleTicketOverSubmitClosedAt() {
    var ticket = SmsScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .build();

    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().minusDays(1));

    var result = smsNotifierService.sendScheduleTicket(ticket);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_CANCELED);
    Assertions.assertThat(result.failedReason()).isEqualTo(BULK_SUBMIT_CLOSED_EXCEPTION.getMessage());
    Assertions.assertThat(result.ableToResend()).isTrue();
    Assertions.assertThat(result.identifier()).isNull();
  }

  @Test
  @DisplayName("retryCount 초과하여 발송한 경우")
  void sendScheduleTicketOverRetryCount() {
    var ticket = SmsScheduleTicket.builder()
        .recordId(1)
        .createdAt(ZonedDateTime.now())
        .retryCount(5L)
        .build();

    var result = smsNotifierService.sendScheduleTicket(ticket);

    Assertions.assertThat(result).isNotNull();
    Assertions.assertThat(result.status()).isEqualTo(SmsRecordStatusType.REQUEST_FAILED);
    Assertions.assertThat(result.failedReason()).isEqualTo(ErrorType.BULK_SEND_RETRY_EXCEEDED_ERROR.getMessage());
    Assertions.assertThat(result.ableToResend()).isTrue();
    Assertions.assertThat(result.identifier()).isNull();
  }

  @Test
  void buildCreateRecord() {
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var billingKey = "billingKey";
    var collectorId = 1L;
    var recordSequence = 2L;
    var receiverNumber = "01012341234";
    var parameters = Map.of("key", "value");
    var requestedAt = ZonedDateTime.now();
    var senderNumber = "15771577";

    var template = SmsTemplateWithPayloadsDetailDto.builder()
        .name("templateName")
        .payloads(Map.of(0, SmsTemplatePayloadDetailDto.builder()
            .entryId(templateId)
            .payloadId(1)
            .type(SmsType.LMS)
            .title("{{key}}")
            .body("{{key}}")
            .build()))
        .build();

    when(sendMetadataService.getSubmitClosedAt(any())).thenReturn(ZonedDateTime.now().plusDays(1));
    when(sendMetadataService.getTemplateSnapshot(any(), eq(SmsTemplateWithPayloadsDetailDto.class))).thenReturn(template);
    when(smsService.contentByteExceeded(any(), any(), any())).thenReturn(false);
    when(adminService.getSmsApplication(applicationId)).thenReturn(SmsApplicationDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .senderNumber(senderNumber)
        .build());

    var createSmsRecordDto = smsNotifierService.buildCreateRecord(
        productId,
        applicationId,
        recordEntryId,
        billingKey,
        collectorId,
        recordSequence,
        receiverNumber,
        parameters,
        requestedAt
    );

    Assertions.assertThat(createSmsRecordDto.productId()).isEqualTo(productId);
    Assertions.assertThat(createSmsRecordDto.applicationId()).isEqualTo(applicationId);
    Assertions.assertThat(createSmsRecordDto.entryId()).isEqualTo(recordEntryId);
    Assertions.assertThat(createSmsRecordDto.collectorId()).isEqualTo(collectorId);
    Assertions.assertThat(createSmsRecordDto.billingKey()).isEqualTo(billingKey);
    Assertions.assertThat(createSmsRecordDto.recordSequence()).isEqualTo(recordSequence);
    Assertions.assertThat(createSmsRecordDto.senderNumber()).isEqualTo(senderNumber);
    Assertions.assertThat(createSmsRecordDto.countryCode()).isEqualTo(82);
    Assertions.assertThat(createSmsRecordDto.recipientNumber()).isEqualTo(receiverNumber);
    Assertions.assertThat(createSmsRecordDto.templateId()).isEqualTo(template.payloads().get(0).entryId());
    Assertions.assertThat(createSmsRecordDto.templateName()).isEqualTo(template.name());
    Assertions.assertThat(createSmsRecordDto.payloadId()).isEqualTo(template.payloads().get(0).payloadId());
    Assertions.assertThat(createSmsRecordDto.type()).isEqualTo(template.payloads().get(0).type());
    Assertions.assertThat(createSmsRecordDto.title()).isEqualTo(parameters.get("key"));
    Assertions.assertThat(createSmsRecordDto.body()).isEqualTo(parameters.get("key"));
    Assertions.assertThat(createSmsRecordDto.status()).isEqualTo(SmsRecordStatusType.REQUEST_ACCEPTED);
    Assertions.assertThat(createSmsRecordDto.requestedAt()).isEqualTo(requestedAt);
    Assertions.assertThat(createSmsRecordDto.requestTarget()).isEqualTo(SmsTargetType.NHN);
    Assertions.assertThat(createSmsRecordDto.failedReason()).isNull();
    Assertions.assertThat(createSmsRecordDto.failedAt()).isNull();
    Assertions.assertThat(createSmsRecordDto.ableToResend()).isTrue();
  }
}