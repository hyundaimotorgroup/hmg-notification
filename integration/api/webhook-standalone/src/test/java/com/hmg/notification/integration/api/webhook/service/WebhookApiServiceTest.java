package com.hmg.notification.integration.api.webhook.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.email.EmailService;
import com.hmg.notification.backends.kakaotalk.KakaotalkService;
import com.hmg.notification.backends.pipeline.PipelineService;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsTrafficType;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.dto.whatsapp.model.setting.webhook.WhatsAppWebhookEndpointResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.base.common.error.WhatsAppException;
import com.hmg.notification.base.common.ticket.ticket.rcs.RcsInboundTicket;
import com.hmg.notification.base.common.ticket.ticket.whatsapp.WhatsAppInboundTicket;
import com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic;
import com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.record.dto.UpdateRcsRecordDeliveryReportDto;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookClient;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookService;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.CreateRcsInboundMessageDto;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.UpdateRcsRecordSeenDto;
import com.hmg.notification.base.domain.whatsapp.record.WhatsAppRecordService;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.CreateWhatsAppInboundMessageDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.UpdateWhatsAppRecordDeliveryReportDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.UpdateWhatsAppRecordSeenDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.WhatsAppRecordDetailDto;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppClient;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppWebhookService;
import com.hmg.notification.base.domain.whatsapp.template.WhatsAppTemplateService;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppDeliveryReportWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppInboundWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppSeenWebhookRequest;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent.InfobipRcsDeliveryError;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent.InfobipRcsDeliveryPrice;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent.InfobipRcsDeliveryReport;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent.InfobipRcsDeliveryStatus;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent.InfobipRcsInbound;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent.InfobipRcsInboundMessage;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent.InfobipRcsInboundPrice;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsSeenEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsSeenEvent.InfobipRcsSeen;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsTrackingEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent.InfobipWhatsAppDeliveryReport;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent.InfobipWhatsAppDeliveryStatus;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent.InfobipWhatsAppDeliveryStatusError;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent.InfobipWhatsAppPrice;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppInboundEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppInboundEvent.InfobipWhatsAppInbound;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppInboundEvent.InfobipWhatsAppInboundMessage;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppSeenEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppSeenEvent.InfobipWhatsAppSeen;
import com.hmg.notification.integration.api.webhook.model.communication.ticket.whatsapp.WhatsAppInboundTicketDto;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

class WebhookApiServiceTest {

  private final EmailService emailService;
  private final SmsService smsService;
  private final KakaotalkService kakaotalkService;
  private final PipelineService pipelineService;
  private final WhatsAppTemplateService whatsAppTemplateService;
  private final WhatsAppRecordService whatsAppRecordService;
  private final WhatsAppWebhookService whatsAppWebhookService;
  private final KafkaTemplate<String, Object> kafkaTemplate;
  private final ObjectMapper objectMapper;
  private final WebhookApiService webhookApiService;
  private final RcsRecordService rcsRecordService;
  private final RcsWebhookService rcsWebhookService;
  private final RcsWebhookClient rcsWebhookClient;
  private final WhatsAppClient whatsAppClient;

  WebhookApiServiceTest() {
    this.emailService = mock(EmailService.class);
    this.smsService = mock(SmsService.class);
    this.kakaotalkService = mock(KakaotalkService.class);
    this.pipelineService = mock(PipelineService.class);
    this.whatsAppTemplateService = mock(WhatsAppTemplateService.class);
    this.whatsAppRecordService = mock(WhatsAppRecordService.class);
    this.whatsAppWebhookService = mock(WhatsAppWebhookService.class);
    this.kafkaTemplate = mock(KafkaTemplate.class);
    this.objectMapper = mock(ObjectMapper.class);
    this.rcsWebhookService = mock(RcsWebhookService.class);
    this.rcsRecordService = mock(RcsRecordService.class);
    this.rcsWebhookClient = mock(RcsWebhookClient.class);
    this.whatsAppClient = mock(WhatsAppClient.class);

    this.webhookApiService = new WebhookApiService(
        emailService,
        smsService,
        kakaotalkService,
        pipelineService,
        whatsAppTemplateService,
        whatsAppRecordService,
        whatsAppWebhookService,
        rcsRecordService,
        kafkaTemplate,
        objectMapper,
        rcsWebhookService,
        rcsWebhookClient,
        whatsAppClient);
  }

  @Test
  void test_publishWhatsAppDeliveryReportFeedback() {
    final String messageId = "msg-delivery-123";

    final InfobipWhatsAppDeliveryReport report = buildDeliveredReport(messageId);
    final InfobipWhatsAppDeliveryReportEvent event = new InfobipWhatsAppDeliveryReportEvent(
        List.of(report));

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishWhatsAppDeliveryReportFeedback(event);

    verify(kafkaTemplate).send(eq(WhatsAppTicketTopic.WHATSAPP_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic()), eq(report));
  }

  @Test
  void test_publishWhatsAppSeenFeedback() {
    final InfobipWhatsAppSeen seen = new InfobipWhatsAppSeen(
        "msg-seen-001", "15771577", "01012341234",
        ZonedDateTime.now(), ZonedDateTime.now(), "app-001", "entity-001");
    final InfobipWhatsAppSeenEvent event = new InfobipWhatsAppSeenEvent(List.of(seen));

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishWhatsAppSeenFeedback(event);

    verify(kafkaTemplate).send(eq(WhatsAppTicketTopic.WHATSAPP_SEEN_FEEDBACK_TOPIC.getTopic()), eq(seen));
  }

  @Test
  void test_publishWhatsAppInboundFeedback() {
    final InfobipWhatsAppInbound inbound = buildInboundEvent("msg-inbound-001", "rcs-inbound-pairedMessageId", "15771577",
        "01012341234");
    final InfobipWhatsAppInboundEvent event = new InfobipWhatsAppInboundEvent(
        List.of(inbound), 1, 0);

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishWhatsAppInboundFeedback(event);

    verify(kafkaTemplate).send(eq(WhatsAppTicketTopic.WHATSAPP_INBOUND_FEEDBACK_TOPIC.getTopic()), eq(inbound));
  }

  @Test
  void test_updateWhatsAppDeliveryReport_delivered() {
    final String messageId = "msg-delivered-123";

    final InfobipWhatsAppDeliveryReport report = buildDeliveredReport(messageId);
    final WhatsAppRecordResult recordResult = mock(WhatsAppRecordResult.class);

    when(whatsAppRecordService.updateRecordStatusAsDelivered(any())).thenReturn(recordResult);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppDeliveryReport(report);

    verify(whatsAppRecordService).updateRecordStatusAsDelivered(any());
    verify(kafkaTemplate).send(eq(WhatsAppTicketTopic.WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()), eq(recordResult));
  }

  @Test
  void test_updateWhatsAppDeliveryReport_delivered_dtoFields() {
    final String messageId = "msg-delivered-dto-check";

    final InfobipWhatsAppDeliveryReport report = buildDeliveredReport(messageId);

    when(whatsAppRecordService.updateRecordStatusAsDelivered(any())).thenReturn(mock(WhatsAppRecordResult.class));
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppDeliveryReport(report);

    ArgumentCaptor<UpdateWhatsAppRecordDeliveryReportDto> captor = ArgumentCaptor.forClass(UpdateWhatsAppRecordDeliveryReportDto.class);
    verify(whatsAppRecordService).updateRecordStatusAsDelivered(captor.capture());

    final var dto = captor.getValue();
    Assertions.assertEquals(messageId, dto.vendorMessageId());
    Assertions.assertEquals(WhatsAppRecordStatusType.DELIVERED, dto.status());
    Assertions.assertEquals(report.status().groupId() + ":" + report.status().id(), dto.vendorDeliveryResultCode());
    Assertions.assertEquals(report.status().name(), dto.vendorDeliveryResultStatus());
    Assertions.assertNull(dto.failedReason());
    Assertions.assertEquals(report.doneAt(), dto.doneAt());
  }

  @Test
  void test_updateWhatsAppDeliveryReport_failed() {
    final String messageId = "msg-failed-123";

    final InfobipWhatsAppDeliveryReport report = buildFailedReport(messageId);
    final WhatsAppRecordResult recordResult = mock(WhatsAppRecordResult.class);

    when(whatsAppRecordService.updateRecordStatusAsDeliveryFailed(any())).thenReturn(recordResult);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppDeliveryReport(report);

    verify(whatsAppRecordService).updateRecordStatusAsDeliveryFailed(any());
    verify(kafkaTemplate).send(eq(WhatsAppTicketTopic.WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()), eq(recordResult));
  }

  @Test
  void test_updateWhatsAppDeliveryReport_failed_dtoFields() {
    final String messageId = "msg-failed-dto-check";
    final ZonedDateTime doneAt = ZonedDateTime.now();

    final InfobipWhatsAppDeliveryReport report = buildFailedReport(messageId);

    when(whatsAppRecordService.updateRecordStatusAsDeliveryFailed(any())).thenReturn(mock(WhatsAppRecordResult.class));
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppDeliveryReport(report);

    ArgumentCaptor<UpdateWhatsAppRecordDeliveryReportDto> captor = ArgumentCaptor.forClass(UpdateWhatsAppRecordDeliveryReportDto.class);
    verify(whatsAppRecordService).updateRecordStatusAsDeliveryFailed(captor.capture());

    final var dto = captor.getValue();
    Assertions.assertEquals(messageId, dto.vendorMessageId());
    Assertions.assertEquals(WhatsAppRecordStatusType.DELIVERY_FAILED, dto.status());
    Assertions.assertEquals("Invalid recipient number", dto.failedReason());
    Assertions.assertEquals(report.error().groupId() + ":" + report.error().id(), dto.vendorDeliveryErrorCode());
    Assertions.assertEquals(report.error().name(), dto.vendorDeliveryErrorStatus());
    Assertions.assertEquals(report.doneAt(), dto.doneAt());
  }

  @Test
  void test_sendWhatsAppDeliveryReportWebhook() {
    final UUID productId = UUID.randomUUID();
    final String endpointUrl = "https://example.com/delivery";
    final var endpoint = mock(WhatsAppWebhookEndpointResult.class);
    final var recordResult = mock(WhatsAppRecordResult.class);

    when(recordResult.productId()).thenReturn(productId);
    when(recordResult.entryId()).thenReturn(UUID.randomUUID());
    when(recordResult.status()).thenReturn(WhatsAppRecordStatusType.DELIVERED);
    when(endpoint.url()).thenReturn(endpointUrl);
    doReturn(List.of(endpoint)).when(whatsAppWebhookService).getEnabledEndpoints(productId, WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK);

    webhookApiService.sendWhatsAppDeliveryReportWebhook(recordResult);

    verify(whatsAppClient).sendWithResponse(eq(endpointUrl), any(WhatsAppDeliveryReportWebhookRequest.class));
  }

  @Test
  void test_updateWhatsAppSeen() {
    final String messageId = "msg-seen-456";
    final ZonedDateTime seenAt = ZonedDateTime.now();

    final InfobipWhatsAppSeen seen = new InfobipWhatsAppSeen(
        messageId, "82101234567", "82109876543",
        ZonedDateTime.now(), seenAt, "app-456", "entity-456");

    final WhatsAppRecordResult recordResult = mock(WhatsAppRecordResult.class);
    when(whatsAppRecordService.updateRecordSeen(any())).thenReturn(recordResult);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppSeen(seen);

    ArgumentCaptor<UpdateWhatsAppRecordSeenDto> captor = ArgumentCaptor.forClass(UpdateWhatsAppRecordSeenDto.class);
    verify(whatsAppRecordService).updateRecordSeen(captor.capture());

    Assertions.assertEquals(messageId, captor.getValue().vendorMessageId());
    Assertions.assertEquals(seenAt, captor.getValue().seenAt());
    verify(kafkaTemplate).send(eq(WhatsAppTicketTopic.WHATSAPP_SEEN_WEBHOOK_TOPIC.getTopic()), eq(recordResult));
  }

  @Test
  void test_sendWhatsAppSeenWebhook() {
    final UUID productId = UUID.randomUUID();
    final String endpointUrl = "https://example.com/seen";
    final var endpoint = mock(WhatsAppWebhookEndpointResult.class);
    final var recordResult = mock(WhatsAppRecordResult.class);

    when(recordResult.productId()).thenReturn(productId);
    when(recordResult.entryId()).thenReturn(UUID.randomUUID());
    when(endpoint.url()).thenReturn(endpointUrl);
    doReturn(List.of(endpoint)).when(whatsAppWebhookService).getEnabledEndpoints(productId, WhatsAppWebhookEventType.MESSAGE_SEEN_FEEDBACK);

    webhookApiService.sendWhatsAppSeenWebhook(recordResult);

    verify(whatsAppClient).sendWithResponse(eq(endpointUrl), any(WhatsAppSeenWebhookRequest.class));
  }

  @Test
  void test_updateWhatsAppInbound() throws JacksonException {
    final UUID productId = UUID.randomUUID();
    final UUID entryId = UUID.randomUUID();
    final Long recordId = 10L;
    final String messageId = "msg-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final String from = "15771577";
    final String to = "01012341234";
    final String messageJson = "{\"type\":\"TEXT\",\"text\":\"Hello\"}";

    final InfobipWhatsAppInboundMessage message = InfobipWhatsAppInboundMessage.builder()
        .type("TEXT")
        .text("Hello")
        .build();

    final InfobipWhatsAppInbound event = buildInboundEventWithMessage(
        messageId, pairedMessageId, from, to, message, null);

    final WhatsAppRecordDetailDto record = WhatsAppRecordDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .recordId(recordId)
        .sender("15771577")
        .recipientNumber("01012341234")
        .idempotencyKey("idem-key-001")
        .trackingKey("track-key-001")
        .build();

    when(whatsAppRecordService.getRecordByVendorMessageId(pairedMessageId)).thenReturn(record);
    when(objectMapper.writeValueAsString(message)).thenReturn(messageJson);
    when(whatsAppRecordService.createInboundMessage(any())).thenReturn(mock());
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppInbound(event);

    verify(whatsAppRecordService).getRecordByVendorMessageId(pairedMessageId);
    verify(whatsAppRecordService).createInboundMessage(any());
    verify(kafkaTemplate).send(
        eq(WhatsAppTicketTopic.WHATSAPP_INBOUND_WEBHOOK_TOPIC.getTopic()), any(WhatsAppInboundTicket.class));
  }

  @Test
  void test_updateWhatsAppInbound_ticketFields() throws JacksonException {
    final UUID productId = UUID.randomUUID();
    final UUID entryId = UUID.randomUUID();
    final UUID templateId = UUID.randomUUID();
    final Long recordId = 10L;
    final String messageId = "msg-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final String from = "15771577";
    final String to = "01012341234";
    final String messageJson = "{\"type\":\"TEXT\"}";
    final var messageObj = InfobipWhatsAppInboundMessage.builder().type("TEXT").build();

    final InfobipWhatsAppInbound event = buildInboundEventWithMessage(messageId, pairedMessageId, from, to, messageObj, null);

    final var record = WhatsAppRecordDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .templateId(templateId)
        .recordId(recordId)
        .sender(from)
        .recipientNumber(to)
        .idempotencyKey("idem-key")
        .trackingKey("track-key")
        .build();

    when(whatsAppRecordService.getRecordByVendorMessageId(pairedMessageId)).thenReturn(record);
    when(objectMapper.writeValueAsString(any())).thenReturn(messageJson);
    when(whatsAppRecordService.createInboundMessage(any())).thenReturn(mock());
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppInbound(event);

    ArgumentCaptor<WhatsAppInboundTicket> ticketCaptor = ArgumentCaptor.forClass(WhatsAppInboundTicket.class);
    verify(kafkaTemplate).send(anyString(), ticketCaptor.capture());

    final WhatsAppInboundTicket ticket = ticketCaptor.getValue();
    Assertions.assertEquals(productId, ticket.productId());
    Assertions.assertEquals(entryId, ticket.entryId());
    Assertions.assertEquals(templateId, ticket.templateId());
    Assertions.assertEquals(from, ticket.sender());
    Assertions.assertEquals(to, ticket.receiverNumber());
    Assertions.assertEquals(messageObj, ticket.message());
    Assertions.assertEquals("idem-key", ticket.idempotencyKey());
    Assertions.assertEquals("track-key", ticket.trackingKey());
  }

  @Test
  void test_updateWhatsAppInbound_withPrice() throws JacksonException {
    final String messageId = "msg-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final var price =
        new InfobipWhatsAppInboundEvent.InfobipWhatsAppInboundPrice(BigDecimal.valueOf(5.0), "USD");

    final var event = buildInboundEventWithMessage(messageId, pairedMessageId, "15771577", "01012341234", null, price);

    final var record = WhatsAppRecordDetailDto.builder()
        .productId(UUID.randomUUID())
        .entryId(UUID.randomUUID())
        .recordId(1L)
        .sender("15771577")
        .recipientNumber("01012341234")
        .build();

    when(whatsAppRecordService.getRecordByVendorMessageId(pairedMessageId)).thenReturn(record);
    when(objectMapper.writeValueAsString(any())).thenReturn("null");
    when(whatsAppRecordService.createInboundMessage(any())).thenReturn(mock());
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateWhatsAppInbound(event);

    ArgumentCaptor<CreateWhatsAppInboundMessageDto> captor = ArgumentCaptor.forClass(CreateWhatsAppInboundMessageDto.class);
    verify(whatsAppRecordService).createInboundMessage(captor.capture());

    Assertions.assertEquals(event.price().pricePerMessage(), captor.getValue().totalMessagePrice());
    Assertions.assertEquals(event.price().currency(), captor.getValue().currency());
  }

  @Test
  void test_updateWhatsAppInbound_exceptionSwallowed() {
    final String messageId = "msg-inbound-exception";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";

    final InfobipWhatsAppInbound event = buildInboundEvent(messageId, pairedMessageId, "15771577", "01012341234");

    when(whatsAppRecordService.getRecordByVendorMessageId(messageId))
        .thenThrow(WhatsAppException.of("Record not found", ErrorType.WHATSAPP_RECORD_STATUS_UPDATING_ERROR));

    Assertions.assertDoesNotThrow(
        () -> webhookApiService.updateWhatsAppInbound(event));

    verify(whatsAppRecordService, never()).createInboundMessage(any());
    verify(kafkaTemplate, never()).send(anyString(), any());
  }

  @Test
  void test_sendWhatsAppInboundWebhook() {
    final UUID productId = UUID.randomUUID();
    final String endpointUrl = "https://example.com/inbound";
    final var endpoint = mock(WhatsAppWebhookEndpointResult.class);
    final WhatsAppInboundTicket ticket = WhatsAppInboundTicketDto.builder()
        .productId(productId)
        .entryId(UUID.randomUUID())
        .sender("15771577")
        .receiverNumber("01012341234")
        .message("Hello")
        .idempotencyKey("idem-key")
        .trackingKey("track-key")
        .build();

    when(endpoint.url()).thenReturn(endpointUrl);
    doReturn(List.of(endpoint)).when(whatsAppWebhookService).getEnabledEndpoints(productId, WhatsAppWebhookEventType.MESSAGE_INBOUND_FEEDBACK);

    webhookApiService.sendWhatsAppInboundWebhook(ticket);

    verify(whatsAppClient).sendWithResponse(eq(endpointUrl), any(WhatsAppInboundWebhookRequest.class));
  }

  private InfobipWhatsAppDeliveryReport buildDeliveredReport(final String messageId) {
    final InfobipWhatsAppPrice price = new InfobipWhatsAppPrice(0.05, "USD");
    final InfobipWhatsAppDeliveryStatus status = new InfobipWhatsAppDeliveryStatus(
        1, 3, "DELIVERED", "DELIVERED", "Message delivered successfully");
    final InfobipWhatsAppDeliveryStatusError error = new InfobipWhatsAppDeliveryStatusError(
        0, "NO_ERROR", "No error", 0, "NO_ERROR", false);
    return new InfobipWhatsAppDeliveryReport(
        "bulk-123", price, status, error, messageId,
        ZonedDateTime.now(), 1, ZonedDateTime.now(), "callback-data", "82101234567", "WHATSAPP");
  }

  private InfobipWhatsAppDeliveryReport buildFailedReport(final String messageId) {
    final InfobipWhatsAppPrice price = new InfobipWhatsAppPrice(5.0, "USD");
    final InfobipWhatsAppDeliveryStatus status = new InfobipWhatsAppDeliveryStatus(
        3, 4, "FAILED", "INVALID_RECIPIENT", "Invalid recipient number");
    final InfobipWhatsAppDeliveryStatusError error = new InfobipWhatsAppDeliveryStatusError(
        4, "INVALID_RECIPIENT", "Invalid recipient number", 1, "ERROR", true);
    return new InfobipWhatsAppDeliveryReport(
        "bulk-456", price, status, error, messageId,
        ZonedDateTime.now(), 0, ZonedDateTime.now(), "callback-data", "82101234567", "WHATSAPP");
  }

  private InfobipWhatsAppInbound buildInboundEvent(
      final String messageId, final String pairedMessageId, final String from, final String to) {
    return buildInboundEventWithMessage(messageId, pairedMessageId, from, to, null, null);
  }

  private InfobipWhatsAppInbound buildInboundEventWithMessage(
      final String messageId, final String pairedMessageId, final String from, final String to,
      final InfobipWhatsAppInboundMessage message,
      final InfobipWhatsAppInboundEvent.InfobipWhatsAppInboundPrice price) {
    return new InfobipWhatsAppInbound(
        "entity-001", "app-001", from, to, "WHATSAPP",
        ZonedDateTime.now(), null, messageId, pairedMessageId, null,
        message, price, null, null);
  }

  // ─────────────────────────────────────────────────────────────────────────────
  // RCS 테스트
  // ─────────────────────────────────────────────────────────────────────────────

  @Test
  void test_publishRcsDeliveryReportFeedback() {
    final var report = buildRcsDeliveredReport("rcs-delivery-001");
    final var event = new InfobipRcsDeliveryReportEvent(List.of(report));

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishRcsDeliveryReportFeedback(event);

    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic()), eq(report));
  }

  @Test
  void test_publishRcsSeenFeedback() {
    final InfobipRcsSeen seen = new InfobipRcsSeen(
        "rcs-seen-001", "15771577", "01012341234",
        ZonedDateTime.now(), ZonedDateTime.now(), "app-001", "entity-001", null);
    final var event = new InfobipRcsSeenEvent(List.of(seen));

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishRcsSeenFeedback(event);

    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_SEEN_FEEDBACK_TOPIC.getTopic()), eq(seen));
  }

  @Test
  void test_publishRcsInboundFeedback() {
    final InfobipRcsInbound inbound = buildRcsInboundEvent("rcs-inbound-messageId", "rcs-inbound-pairedMessageId", "15771577", "01012341234");
    final var event = new InfobipRcsInboundEvent(List.of(inbound), 1, 0);

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishRcsInboundFeedback(event);

    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_INBOUND_FEEDBACK_TOPIC.getTopic()), eq(inbound));
  }

  @Test
  void test_publishRcsTrackingFeedback() {
    final var event = new InfobipRcsTrackingEvent(
        "CLICK", "01012341234", "https://example.com",
        System.currentTimeMillis(), "rcs-tracking-001", "bulk-001",
        null, null, null, "app-001", "entity-001");

    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.publishRcsTrackingFeedback(event);

    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_TRACKING_FEEDBACK_TOPIC.getTopic()), eq(event));
  }

  @Test
  void test_updateRcsDeliveryReport_Delivered() {
    final var report = buildRcsDeliveredReport("rcs-delivered-001");
    final var recordResult = mock(RcsRecordResult.class);

    when(rcsRecordService.updateRecordStatusAsDelivered(any())).thenReturn(recordResult);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsDeliveryReport(report);

    verify(rcsRecordService).updateRecordStatusAsDelivered(any());
    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()), eq(recordResult));
  }

  @Test
  void test_updateRcsDeliveryReport_DeliveryFailed() {
    final var report = buildRcsFailedReport("rcs-failed-001");
    final var recordResult = mock(RcsRecordResult.class);

    when(rcsRecordService.updateRecordStatusAsDeliveryFailed(any())).thenReturn(recordResult);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsDeliveryReport(report);

    verify(rcsRecordService).updateRecordStatusAsDeliveryFailed(any());
    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()), eq(recordResult));
  }

  @Test
  void test_updateRcsDeliveryReport_dtoFields() {
    final String messageId = "rcs-dto-check-001";
    final var doneAt = ZonedDateTime.now();
    final var report = buildRcsDeliveredReport(messageId);

    when(rcsRecordService.updateRecordStatusAsDelivered(any())).thenReturn(mock(RcsRecordResult.class));
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsDeliveryReport(report);

    final ArgumentCaptor<UpdateRcsRecordDeliveryReportDto> captor =
        ArgumentCaptor.forClass(UpdateRcsRecordDeliveryReportDto.class);
    verify(rcsRecordService).updateRecordStatusAsDelivered(captor.capture());

    final var dto = captor.getValue();
    Assertions.assertEquals(messageId, dto.vendorMessageId());
    Assertions.assertEquals(RcsRecordStatusType.DELIVERED, dto.status());
    Assertions.assertEquals(report.status().groupId() + ":" + report.status().id(), dto.vendorDeliveryResultCode());
    Assertions.assertEquals(report.status().name(), dto.vendorDeliveryResultStatus());
    Assertions.assertNull(dto.failedReason()); // error.id() == 0
    Assertions.assertEquals(report.doneAt(), dto.doneAt());
  }

  @Test
  void test_updateRcsSeen() {
    final String messageId = "rcs-seen-456";
    final ZonedDateTime seenAt = ZonedDateTime.now();

    final InfobipRcsSeen seen = new InfobipRcsSeen(
        messageId, "15771577", "01012341234",
        ZonedDateTime.now(), seenAt, "app-001", "entity-001", null);

    final var recordResult = mock(RcsRecordResult.class);
    when(rcsRecordService.updateRecordSeen(any())).thenReturn(recordResult);
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsSeen(seen);

    final ArgumentCaptor<UpdateRcsRecordSeenDto> captor = ArgumentCaptor.forClass(UpdateRcsRecordSeenDto.class);
    verify(rcsRecordService).updateRecordSeen(captor.capture());

    Assertions.assertEquals(messageId, captor.getValue().vendorMessageId());
    Assertions.assertEquals(seenAt, captor.getValue().seenAt());
    verify(kafkaTemplate).send(eq(RcsWebhookTicketTopic.RCS_SEEN_WEBHOOK_TOPIC.getTopic()), eq(recordResult));
  }

  @Test
  void test_updateRcsInbound() throws JacksonException {
    final UUID productId = UUID.randomUUID();
    final UUID entryId = UUID.randomUUID();
    final Long recordId = 10L;
    final String messageId = "rcs-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final String from = "15771577";
    final String to = "01012341234";
    final String messageJson = "{\"type\":\"TEXT\",\"text\":\"Hello\"}";

    final InfobipRcsInboundMessage message = new InfobipRcsInboundMessage("TEXT", "Hello");
    final InfobipRcsInbound event = buildRcsInboundEventWithMessage(messageId, pairedMessageId, from, to, message, null);

    final var record = mock(RcsRecordResult.class);
    when(record.productId()).thenReturn(productId);
    when(record.entryId()).thenReturn(entryId);
    when(record.recordId()).thenReturn(recordId);
    when(record.sender()).thenReturn(from);
    when(record.recipientNumber()).thenReturn(to);

    when(rcsRecordService.getRecordByVendorMessageId(pairedMessageId)).thenReturn(record);
    when(objectMapper.writeValueAsString(message)).thenReturn(messageJson);
    when(rcsRecordService.createInboundMessage(any())).thenReturn(mock());
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsInbound(event);

    verify(rcsRecordService).getRecordByVendorMessageId(pairedMessageId);
    final ArgumentCaptor<CreateRcsInboundMessageDto> inboundCaptor =
        ArgumentCaptor.forClass(CreateRcsInboundMessageDto.class);
    verify(rcsRecordService).createInboundMessage(inboundCaptor.capture());
    Assertions.assertEquals(recordId, inboundCaptor.getValue().recordId());
    verify(kafkaTemplate).send(
        eq(RcsWebhookTicketTopic.RCS_INBOUND_WEBHOOK_TOPIC.getTopic()), any(RcsInboundTicket.class));
  }

  @Test
  void test_updateRcsInbound_ticketFields() throws JacksonException {
    final UUID productId = UUID.randomUUID();
    final UUID entryId = UUID.randomUUID();
    final UUID templateId = UUID.randomUUID();
    final Long recordId = 10L;
    final String messageId = "rcs-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final String from = "15771577";
    final String to = "01012341234";
    final String messageJson = "{\"type\":\"TEXT\"}";
    final var messageObj = new InfobipRcsInboundMessage("TEXT", null);

    final InfobipRcsInbound event = buildRcsInboundEventWithMessage(messageId, pairedMessageId, from, to, messageObj, null);

    final var record = mock(RcsRecordResult.class);
    when(record.productId()).thenReturn(productId);
    when(record.entryId()).thenReturn(entryId);
    when(record.templateId()).thenReturn(templateId);
    when(record.recordId()).thenReturn(recordId);
    when(record.sender()).thenReturn(from);
    when(record.recipientNumber()).thenReturn(to);
    when(record.idempotencyKey()).thenReturn("idem-key");
    when(record.trackingKey()).thenReturn("track-key");

    when(rcsRecordService.getRecordByVendorMessageId(pairedMessageId)).thenReturn(record);
    when(objectMapper.writeValueAsString(any())).thenReturn(messageJson);
    when(rcsRecordService.createInboundMessage(any())).thenReturn(mock());
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsInbound(event);

    final ArgumentCaptor<RcsInboundTicket> ticketCaptor = ArgumentCaptor.forClass(RcsInboundTicket.class);
    verify(kafkaTemplate).send(anyString(), ticketCaptor.capture());

    final RcsInboundTicket ticket = ticketCaptor.getValue();
    Assertions.assertEquals(productId, ticket.productId());
    Assertions.assertEquals(entryId, ticket.entryId());
    Assertions.assertEquals(templateId, ticket.templateId());
    Assertions.assertEquals(from, ticket.sender());
    Assertions.assertEquals(to, ticket.receiverNumber());
    Assertions.assertEquals(messageObj, ticket.message());
    Assertions.assertEquals("idem-key", ticket.idempotencyKey());
    Assertions.assertEquals("track-key", ticket.trackingKey());
  }

  @Test
  void test_updateRcsInbound_withPrice() throws JacksonException {
    final String messageId = "rcs-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final var price = new InfobipRcsInboundPrice("BASIC", BigDecimal.valueOf(0.5), "USD");
    final InfobipRcsInbound event = buildRcsInboundEventWithMessage(
        messageId, pairedMessageId, "15771577", "01012341234", null, price);

    final var record = mock(RcsRecordResult.class);
    when(record.productId()).thenReturn(UUID.randomUUID());
    when(record.entryId()).thenReturn(UUID.randomUUID());
    when(record.recordId()).thenReturn(1L);
    when(record.sender()).thenReturn("15771577");
    when(record.recipientNumber()).thenReturn("01012341234");

    when(rcsRecordService.getRecordByVendorMessageId(pairedMessageId)).thenReturn(record);
    when(objectMapper.writeValueAsString(any())).thenReturn("null");
    when(rcsRecordService.createInboundMessage(any())).thenReturn(mock());
    when(kafkaTemplate.send(anyString(), any())).thenReturn(mock());

    webhookApiService.updateRcsInbound(event);

    final ArgumentCaptor<CreateRcsInboundMessageDto> captor =
        ArgumentCaptor.forClass(CreateRcsInboundMessageDto.class);
    verify(rcsRecordService).createInboundMessage(captor.capture());

    Assertions.assertEquals(price.pricePerMessage(), captor.getValue().totalMessagePrice());
    Assertions.assertEquals(price.currency(), captor.getValue().currency());
    Assertions.assertEquals(RcsTrafficType.BASIC.name(), captor.getValue().trafficType());
  }

  @Test
  void test_updateRcsInbound_exceptionSwallowed() {
    final String messageId = "rcs-inbound-messageId";
    final String pairedMessageId = "rcs-inbound-pairedMessageId";
    final InfobipRcsInbound event = buildRcsInboundEvent(messageId, pairedMessageId, "15771577", "01012341234");

    when(rcsRecordService.getRecordByVendorMessageId(messageId))
        .thenThrow(RcsException.of("Record not found", ErrorType.RCS_RECORD_STATUS_UPDATING_ERROR));

    Assertions.assertDoesNotThrow(() -> webhookApiService.updateRcsInbound(event));

    verify(rcsRecordService, never()).createInboundMessage(any());
    verify(kafkaTemplate, never()).send(anyString(), any());
  }

  // ─── RCS 헬퍼 메서드 ──────────────────────────────────────────────────────────

  private InfobipRcsDeliveryReport buildRcsDeliveredReport(final String messageId) {
    final var price = new InfobipRcsDeliveryPrice("BASIC", 0.05, "USD");
    final var status = new InfobipRcsDeliveryStatus(3, "DELIVERED", 1, "DELIVERED", "Message delivered", null);
    final var error = new InfobipRcsDeliveryError(0, "NO_ERROR", 0, "NO_ERROR", "No error", false);
    return new InfobipRcsDeliveryReport(
        "bulk-001", "RCS", price, status, error, null,
        messageId, ZonedDateTime.now(), null, 1, ZonedDateTime.now(),
        null, null, "01012341234", "15771577", null, null);
  }

  private InfobipRcsDeliveryReport buildRcsFailedReport(final String messageId) {
    final var price = new InfobipRcsDeliveryPrice("BASIC", 0.05, "USD");
    final var status = new InfobipRcsDeliveryStatus(5, "REJECTED", 4, "INVALID_RECIPIENT", "Invalid recipient", null);
    final var error = new InfobipRcsDeliveryError(1, "ERROR", 4, "INVALID_RECIPIENT", "Invalid recipient number", true);
    return new InfobipRcsDeliveryReport(
        "bulk-002", "RCS", price, status, error, null,
        messageId, ZonedDateTime.now(), null, 1, ZonedDateTime.now(),
        null, null, "01012341234", "15771577", null, null);
  }

  private InfobipRcsInbound buildRcsInboundEvent(
      final String messageId, final String pairedMessageId, final String from, final String to) {
    return buildRcsInboundEventWithMessage(messageId, pairedMessageId, from, to, null, null);
  }

  private InfobipRcsInbound buildRcsInboundEventWithMessage(
      final String messageId, final String pairedMessageId, final String from, final String to,
      final InfobipRcsInboundMessage message,
      final InfobipRcsInboundPrice price) {
    return new InfobipRcsInbound(
        null, from, to, "RCS",
        ZonedDateTime.now(), null, null, null,
        messageId, pairedMessageId, null,
        message, price, null, null);
  }
}
