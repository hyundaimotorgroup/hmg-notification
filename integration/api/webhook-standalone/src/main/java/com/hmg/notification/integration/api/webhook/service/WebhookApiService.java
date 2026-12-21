package com.hmg.notification.integration.api.webhook.service;

import tools.jackson.databind.ObjectMapper;
import com.hmg.notification.backends.email.EmailService;
import com.hmg.notification.backends.kakaotalk.KakaotalkService;
import com.hmg.notification.backends.pipeline.PipelineService;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.email.model.record.EmailRecordResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordResult;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.common.dto.rcs.model.record.RcsRecordResult;
import com.hmg.notification.base.common.dto.rcs.model.record.crud.UpdateRcsRecordDeliveryReport;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordResult;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesBounceSubType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesBounceType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesComplaintFeedbackType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppWebhookEventType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppRecordResult;
import com.hmg.notification.base.common.error.NhnCloudSmsErrorType;
import com.hmg.notification.base.common.ticket.ticket.rcs.RcsInboundTicket;
import com.hmg.notification.base.common.ticket.ticket.sms.management.SmsSendResultTicket;
import com.hmg.notification.base.common.ticket.ticket.whatsapp.WhatsAppInboundTicket;
import com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic;
import com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic;
import com.hmg.notification.base.domain.rcs.record.RcsRecordService;
import com.hmg.notification.base.domain.rcs.record.dto.UpdateRcsRecordDeliveryReportDto;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookClient;
import com.hmg.notification.base.domain.rcs.setting.webhook.RcsWebhookService;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.CreateRcsInboundMessageDto;
import com.hmg.notification.base.domain.rcs.setting.webhook.model.dto.UpdateRcsRecordSeenDto;
import com.hmg.notification.base.domain.rcs.webhook.model.communication.RcsDeliveryReportWebhookRequest;
import com.hmg.notification.base.domain.rcs.webhook.model.communication.RcsInboundWebhookRequest;
import com.hmg.notification.base.domain.rcs.webhook.model.communication.RcsSeenWebhookRequest;
import com.hmg.notification.base.domain.sms.record.model.dto.UpdateAwsRecordStatusDto;
import com.hmg.notification.base.domain.whatsapp.record.WhatsAppRecordService;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.CreateWhatsAppInboundMessageDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.UpdateWhatsAppRecordDeliveryReportDto;
import com.hmg.notification.base.domain.whatsapp.record.model.dto.UpdateWhatsAppRecordSeenDto;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppClient;
import com.hmg.notification.base.domain.whatsapp.setting.webhook.WhatsAppWebhookService;
import com.hmg.notification.base.domain.whatsapp.template.WhatsAppTemplateService;
import com.hmg.notification.base.domain.whatsapp.template.model.dto.UpdateWhatsAppTemplateStatusDto;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppDeliveryReportWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppInboundWebhookRequest;
import com.hmg.notification.base.domain.whatsapp.webhook.model.communication.WhatsAppSeenWebhookRequest;
import com.hmg.notification.integration.api.webhook.model.communication.aws.eum.AwsEumFeedbackRequest;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.AwsSesFeedbackRequest;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsDeliveryReportEvent.InfobipRcsDeliveryReport;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent.InfobipRcsInbound;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsInboundEvent.InfobipRcsInboundPrice;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsSeenEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsSeenEvent.InfobipRcsSeen;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.rcs.InfobipRcsTrackingEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppDeliveryReportEvent.InfobipWhatsAppDeliveryReport;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppInboundEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppInboundEvent.InfobipWhatsAppInbound;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppSeenEvent;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppSeenEvent.InfobipWhatsAppSeen;
import com.hmg.notification.integration.api.webhook.model.communication.infobip.whatsapp.InfobipWhatsAppTemplateUpdateEvent;
import com.hmg.notification.integration.api.webhook.model.communication.nhn.kakaotalk.NhnKakaotalkFeedbackRequest;
import com.hmg.notification.integration.api.webhook.model.communication.nhn.kakaotalk.NhnKakaotalkFeedbackResultCodeHook;
import com.hmg.notification.integration.api.webhook.model.communication.nhn.sms.NhnSmsFeedbackRequest;
import com.hmg.notification.integration.api.webhook.model.communication.nhn.sms.NhnSmsFeedbackResultCodeHook;
import com.hmg.notification.integration.api.webhook.model.communication.ticket.rcs.RcsInboundTicketDto;
import com.hmg.notification.integration.api.webhook.model.communication.ticket.whatsapp.WhatsAppInboundTicketDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.utils.StringUtils;

// TODO: Each method of this class has to be fault tolerant on any failures.
//                       It is also necessary to be managing DLQ.
@Slf4j
@Service
public class WebhookApiService {

  private static final String AWS_SES_FEEDBACK_TOPIC = "ses-feedback";
  private static final String NHN_SMS_FEEDBACK_TOPIC = "sms-feedback";
  private static final String AWS_SMS_FEEDBACK_TOPIC = "aws-sms-feedback";
  private static final String NHN_KAKAOTALK_FEEDBACK_TOPIC = "kakaotalk-feedback";
  private static final String EMAIL_WEBHOOK_TOPIC = "email-webhook";
  private static final String SMS_WEBHOOK_TOPIC = "sms-webhook";
  private static final String KAKAOTALK_WEBHOOK_TOPIC = "kakaotalk-message-delivery-webhook";

  private final EmailService emailService;
  private final SmsService smsService;
  private final KakaotalkService kakaotalkService;
  private final PipelineService pipelineService;
  private final WhatsAppTemplateService whatsAppTemplateService;
  private final WhatsAppRecordService whatsAppRecordService;
  private final WhatsAppWebhookService whatsAppWebhookService;
  private final RcsRecordService rcsRecordService;
  private final KafkaTemplate<String, Object> kafkaTemplate;
  private final ObjectMapper objectMapper;
  private static final ZoneId KST = ZoneId.of("Asia/Seoul");
  private final RcsWebhookService rcsWebhookService;
  private final RcsWebhookClient rcsWebhookClient;
  private final WhatsAppClient whatsAppClient;

  WebhookApiService(
      @NonNull final EmailService emailService,
      @NonNull final SmsService smsService,
      @NonNull final KakaotalkService kakaotalkService,
      @NonNull final PipelineService pipelineService,
      @NonNull final WhatsAppTemplateService whatsAppTemplateService,
      @NonNull final WhatsAppRecordService whatsAppRecordService,
      @NonNull final WhatsAppWebhookService whatsAppWebhookService,
      @NonNull final RcsRecordService rcsRecordService,
      @NonNull final KafkaTemplate<String, Object> kafkaTemplate,
      @NonNull final ObjectMapper objectMapper,
      @NonNull final RcsWebhookService rcsWebhookService,
      @NonNull final RcsWebhookClient rcsWebhookClient,
      @NonNull final WhatsAppClient whatsAppClient) {
    this.emailService = emailService;
    this.smsService = smsService;
    this.kakaotalkService = kakaotalkService;
    this.pipelineService = pipelineService;
    this.whatsAppTemplateService = whatsAppTemplateService;
    this.whatsAppRecordService = whatsAppRecordService;
    this.whatsAppWebhookService = whatsAppWebhookService;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
    this.rcsRecordService = rcsRecordService;
    this.rcsWebhookService = rcsWebhookService;
    this.rcsWebhookClient = rcsWebhookClient;
    this.whatsAppClient = whatsAppClient;
  }

  public void feedbackAwsSes(final AwsSesFeedbackRequest request) {
    final var result = kafkaTemplate.send(AWS_SES_FEEDBACK_TOPIC, request);

    result.handleAsync(WebhookApiService::handleResponse);
  }

  public void feedbackNhnSms(final NhnSmsFeedbackRequest<NhnSmsFeedbackResultCodeHook> request) {
    for (final var hook : request.hooks()) {
      final var result = kafkaTemplate.send(NHN_SMS_FEEDBACK_TOPIC, hook);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void feedbackAwsSms(final AwsEumFeedbackRequest request) {
    final var receiveDate = request.messageRequestTimestamp() != null
        ? ZonedDateTime.ofInstant(Instant.ofEpochMilli(request.messageRequestTimestamp()), ZoneId.of("UTC"))
        : null;
    final var smsSendResultTicket = SmsSendResultTicket.builder()
        .messageId(request.messageId())
        .recipientSeq(1L)
        .messageStatus(request.messageStatus())
        .resultCode(request.eventType())
        .receiveDate(receiveDate)
        .smsTargetType(SmsTargetType.AWS)
        .totalMessageParts(request.totalMessageParts())
        .totalMessagePrice(request.totalMessagePrice())
        .totalCarrierFee(request.totalCarrierFee())
        .build();

    final var result = kafkaTemplate.send(AWS_SMS_FEEDBACK_TOPIC, smsSendResultTicket);

    result.handleAsync(WebhookApiService::handleResponse);
  }

  public void feedbackNhnKakaotalk(final NhnKakaotalkFeedbackRequest<NhnKakaotalkFeedbackResultCodeHook> request) {
    for (final var hook : request.hooks()) {
      final var result = kafkaTemplate.send(NHN_KAKAOTALK_FEEDBACK_TOPIC, hook);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void publishWhatsAppTemplateUpdateFeedback(final InfobipWhatsAppTemplateUpdateEvent event) {
    final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_TEMPLATE_FEEDBACK_TOPIC.getTopic(), event);

    result.handleAsync(WebhookApiService::handleResponse);
  }

  public void publishWhatsAppDeliveryReportFeedback(final InfobipWhatsAppDeliveryReportEvent event) {
    for (var report : event.results()) {
      final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic(), report);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void publishWhatsAppSeenFeedback(final InfobipWhatsAppSeenEvent event) {
    for (var report : event.results()) {
      final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_SEEN_FEEDBACK_TOPIC.getTopic(), report);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void publishWhatsAppInboundFeedback(final InfobipWhatsAppInboundEvent event) {
    for (var report : event.results()) {
      final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_INBOUND_FEEDBACK_TOPIC.getTopic(), report);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  @KafkaListener(
      id = AWS_SES_FEEDBACK_TOPIC + "-listener",
      topics = AWS_SES_FEEDBACK_TOPIC,
      groupId = "aws-ses-feedback")
  public void resolveAwsSesFeedback(final AwsSesFeedbackRequest request) {
    final var notificationType = request.eventType();
    final var messageId = request.mail().messageId();

    final var records = switch (AwsSesNotificationType.convert(notificationType)) {
      case DELIVERY -> emailService.delivered(
          messageId, request.delivery().recipients(),
          request.delivery().timestamp());
      case BOUNCE -> emailService.bounced(
          messageId, request.bounce().timestamp(),
          AwsSesBounceType.convert(request.bounce().bounceType()),
          AwsSesBounceSubType.convert(request.bounce().bounceSubType()),
          request.bounce().bouncedRecipients());
      case COMPLAINT -> emailService.complained(
          messageId, request.complaint().timestamp(),
          AwsSesComplaintFeedbackType.convert(request.complaint().complaintFeedbackType()),
          request.complaint().complainedRecipients());
      case OPEN -> emailService.open(
          messageId, request.open().timestamp(),
          request.mail().destination());
      // TODO : click need to discuss with SP
//      case CLICK -> emailService.click(
//          messageId, request.open().timestamp(),
//          request.mail().destination());
      default -> CollectionUtils.emptyCollection();
    };

    for (final var record : records) {
      // NOTE: Kafka endpoint could be changed if the interface of webhook is decided to use client side kafka.
      final var result = kafkaTemplate.send(EMAIL_WEBHOOK_TOPIC, record);
      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  @KafkaListener(
      id = NHN_SMS_FEEDBACK_TOPIC + "-listener",
      topics = NHN_SMS_FEEDBACK_TOPIC,
      groupId = "nhn-sms-feedback")
  public void resolveNhnSmsFeedback(ConsumerRecord<String, NhnSmsFeedbackResultCodeHook> consumerRecord) {
    final NhnSmsFeedbackResultCodeHook request = consumerRecord.value();
    final var resultCode = request.resultCode();
    final var failedReason = NhnCloudSmsErrorType.getErrorType(Integer.valueOf(resultCode)).getResultMessage();
    final var requestId = request.requestId();

    var receiveDate = request.receiveDate() != null ?
        request.receiveDate().atZone(KST) :
        ZonedDateTime.ofInstant(Instant.ofEpochMilli(consumerRecord.timestamp()), KST);

    final var record = StringUtils.equals("1000", resultCode) ?
        smsService.delivered(
            requestId,
            request.recipientSeq(),
            receiveDate) :
        smsService.deliveryFailed(
            requestId, request.recipientSeq(), resultCode,
            request.messageStatus(), failedReason, receiveDate);

    // NOTE: Kafka endpoint could be changed if the interface of webhook is decided to use client side kafka.
    final var result = kafkaTemplate.send(SMS_WEBHOOK_TOPIC, record);
    result.handleAsync(WebhookApiService::handleResponse);
  }

  @KafkaListener(
      id = AWS_SMS_FEEDBACK_TOPIC + "-listener",
      topics = AWS_SMS_FEEDBACK_TOPIC,
      groupId = "aws-sms-feedback")
  public void resolveAwsSmsFeedback(final SmsSendResultTicket request) {
    final var updateRecordStatusDto = UpdateAwsRecordStatusDto.builder()
        .cspMessageId(request.messageId())
        .recipientSeq(request.recipientSeq())
        .cspMessageStatus(request.messageStatus())
        .cspResultCode(request.resultCode())
        .receiveDate(request.receiveDate())
        .smsTargetType(request.smsTargetType())
        .totalMessageParts(request.totalMessageParts())
        .totalMessagePrice(request.totalMessagePrice())
        .totalCarrierFee(request.totalCarrierFee())
        .build();

    final var record = smsService.updateRecordDeliveryResult(updateRecordStatusDto);

    final var result = kafkaTemplate.send(SMS_WEBHOOK_TOPIC, record);
    result.handleAsync(WebhookApiService::handleResponse);
  }

  @KafkaListener(
      id = NHN_KAKAOTALK_FEEDBACK_TOPIC + "-listener",
      topics = NHN_KAKAOTALK_FEEDBACK_TOPIC,
      groupId = "nhn-kakaotalk-feedback")
  public void resolveNhnKakaotalkFeedback(final NhnKakaotalkFeedbackResultCodeHook request) {
    final var resultCode = request.resultCode();
    final var failedReason = request.resultCode();
    final var requestId = request.requestId();
    final var receiveDateTime = LocalDateTime.parse(
        request.receiveDate(),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).atZone(KST);

    var kakaotalkRecordResult = kakaotalkService.updateDeliveryResult(
        requestId,
        request.recipientSeq(),
        resultCode,
        failedReason,
        receiveDateTime);

    log.info(
        "Completed to update Kakaotalk record result. kakaotalkRecordResult: {}",
        kakaotalkRecordResult);

    final var result = kafkaTemplate.send(KAKAOTALK_WEBHOOK_TOPIC, kakaotalkRecordResult);
    result.handleAsync(WebhookApiService::handleResponse);
  }

  @KafkaListener(
      id = EMAIL_WEBHOOK_TOPIC + "-listener",
      topics = EMAIL_WEBHOOK_TOPIC,
      groupId = "email-webhook")
  public void sendEmailWebhook(final EmailRecordResult request) {
    emailService.sendFeedbackWebhook(request);
  }

  @KafkaListener(
      id = SMS_WEBHOOK_TOPIC + "-listener",
      topics = SMS_WEBHOOK_TOPIC,
      groupId = "sms-feedback")
  public void sendSmsWebhook(final SmsRecordResult request) {
    pipelineService.publishSendResult(
        NotificationType.SMS,
        request.entryId(),
        request.status().name());
    smsService.sendFeedbackWebhook(request);
  }

  @KafkaListener(
      id = KAKAOTALK_WEBHOOK_TOPIC + "-listener",
      topics = KAKAOTALK_WEBHOOK_TOPIC,
      groupId = "kakaotalk-message-delivery-webhook")
  public void sendKakaotalkMessageDeliveryWebhook(final KakaotalkRecordResult request) {
    pipelineService.publishSendResult(
        NotificationType.KAKAOTALK,
        request.entryId(),
        request.status().name());
    kakaotalkService.sendFeedbackWebhook(request);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_TEMPLATE_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_TEMPLATE_FEEDBACK_TOPIC.getTopic()}",
      groupId = "whatsapp-template-webhook")
  public void updateWhatsAppTemplate(final InfobipWhatsAppTemplateUpdateEvent event) {
    var result = whatsAppTemplateService.updateTemplateStatus(event.messageTemplateId(), UpdateWhatsAppTemplateStatusDto.builder()
        .type(event.change().type())
        .newStatus(event.change().newStatus())
        .newCategory(event.change().newCategory())
        .reason(event.change().reason())
        .newQualityScore(event.change().newQualityScore())
        .build());

    log.info("Completed to update WhatsApp template. event: {}, result: {}", event, result);
  }

  private static Void handleResponse(
      final SendResult<String, Object> sendResult,
      final Throwable throwable) {
    if (throwable != null) {
      log.error("Failed to send feedback request to kafka; {}", sendResult, throwable);
      return null;
    }
    log.debug("Response queued successfully; {}", sendResult);

    return null;
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic()}",
      groupId = "whatsapp-delivery-report")
  public void updateWhatsAppDeliveryReport(final InfobipWhatsAppDeliveryReport report) {
    final var dto = toDeliveryReportDto(report);

    final var record = switch (dto.status()) {
      case DELIVERED -> whatsAppRecordService.updateRecordStatusAsDelivered(dto);
      case DELIVERY_FAILED -> whatsAppRecordService.updateRecordStatusAsDeliveryFailed(dto);
      default -> {
        log.info("Failed to update WhatsApp delivery report. report: {}", report);
        yield null;
      }
    };

    if (record != null) {
      final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic(), record);
      result.handleAsync(WebhookApiService::handleResponse);

      log.info("Completed to update WhatsApp delivery report. report: {}", report);
    }
  }

  private UpdateRcsRecordDeliveryReport toDeliveryReportDto(final InfobipRcsDeliveryReport report) {
    return UpdateRcsRecordDeliveryReportDto.builder()
        .vendorMessageId(report.messageId())
        .status(report.status().groupId() == 3 ? RcsRecordStatusType.DELIVERED : RcsRecordStatusType.DELIVERY_FAILED)
        .vendorDeliveryResultCode(report.status().groupId() + ":" + report.status().id())
        .vendorDeliveryResultStatus(report.status().name())
        .vendorDeliveryErrorCode(report.error().groupId() + ":" + report.error().id())
        .vendorDeliveryErrorStatus(report.error().name())
        .totalMessageParts(report.messageCount().longValue())
        .totalMessagePrice(BigDecimal.valueOf(report.price().pricePerMessage()))
        .currency(report.price().currency())
        .trafficType(report.price().trafficType())
        .failedReason(report.error().id() == 0 ? null : report.error().description())
        .doneAt(report.doneAt())
        .build();
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()}",
      groupId = "whatsapp-delivery-report-webhook")
  public void sendWhatsAppDeliveryReportWebhook(final WhatsAppRecordResult record) {
    final var endpoints = whatsAppWebhookService.getEnabledEndpoints(record.productId(), WhatsAppWebhookEventType.MESSAGE_DELIVERY_FEEDBACK);
    final var requestBody = WhatsAppDeliveryReportWebhookRequest.toDeliveryReportWebhookRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      whatsAppClient.sendWithResponse(endpoint.url(), requestBody);
    }

    log.info("Completed to send WhatsApp delivery report webhook. record: {}", record);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_SEEN_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_SEEN_FEEDBACK_TOPIC.getTopic()}",
      groupId = "whatsapp-message-seen")
  public void updateWhatsAppSeen(final InfobipWhatsAppSeen event) {
    final var updateWhatsAppRecordSeen = UpdateWhatsAppRecordSeenDto.builder()
        .vendorMessageId(event.messageId())
        .seenAt(event.seenAt())
        .build();

    var record = whatsAppRecordService.updateRecordSeen(updateWhatsAppRecordSeen);

    final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_SEEN_WEBHOOK_TOPIC.getTopic(), record);
    result.handleAsync(WebhookApiService::handleResponse);

    log.info("Completed to update WhatsApp seen event. event: {}", event);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_SEEN_WEBHOOK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_SEEN_WEBHOOK_TOPIC.getTopic()}",
      groupId = "whatsapp-seen-webhook")
  public void sendWhatsAppSeenWebhook(final WhatsAppRecordResult record) {
    final var endpoints = whatsAppWebhookService.getEnabledEndpoints(record.productId(), WhatsAppWebhookEventType.MESSAGE_SEEN_FEEDBACK);
    final var requestBody = WhatsAppSeenWebhookRequest.toWhatsAppSeenWebhookRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      whatsAppClient.sendWithResponse(endpoint.url(), requestBody);
    }

    log.info("Completed to send WhatsApp seen webhook. record: {}", record);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_INBOUND_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_INBOUND_FEEDBACK_TOPIC.getTopic()}",
      groupId = "whatsapp-message-inbound")
  public void updateWhatsAppInbound(final InfobipWhatsAppInbound event) {
    try {
      final var record = whatsAppRecordService.getRecordByVendorMessageId(event.pairedMessageId());

      final var messageJson = objectMapper.writeValueAsString(event.message());
      final var totalMessagePrice = event.price() != null ? event.price().pricePerMessage() : null;
      final var currency = event.price() != null ? event.price().currency() : null;

      final var createInboundRecord = CreateWhatsAppInboundMessageDto.of(
          record.productId(),
          record.applicationId(),
          record.entryId(),
          record.recordId(),
          event.from(),
          event.to(),
          event.messageId(),
          messageJson,
          event.receivedAt(),
          totalMessagePrice,
          currency);

      whatsAppRecordService.createInboundMessage(createInboundRecord);

      var ticket = WhatsAppInboundTicketDto.builder()
          .productId(record.productId())
          .entryId(record.entryId())
          .templateId(record.templateId())
          .sender(record.sender())
          .receiverNumber(record.recipientNumber())
          .message(event.message())
          .idempotencyKey(record.idempotencyKey())
          .trackingKey(record.trackingKey())
          .build();

      final var result = kafkaTemplate.send(WhatsAppTicketTopic.WHATSAPP_INBOUND_WEBHOOK_TOPIC.getTopic(), ticket);
      result.handleAsync(WebhookApiService::handleResponse);

      log.info("Completed to create WhatsApp inbound message. event: {}", event);
    } catch (final Exception e) {
      log.error("Failed to create WhatsApp inbound message. event: {}", event, e);
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic()}",
      groupId = "rcs-delivery-report-webhook"
  )
  public void sendRcsDeliveryReportWebhook(final RcsRecordResult record) {
    final var endpoints =
        rcsWebhookService.getEnabledRcsWebhookEndpoints(record.productId(), RcsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK);
    final var requestBody = RcsDeliveryReportWebhookRequest.toRcsDeliveryReportWebhookRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      rcsWebhookClient.sendWithoutResponse(endpoint.url(), requestBody);
    }

    log.info("Completed to send RCS delivery report webhook. record: {}", record);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_INBOUND_WEBHOOK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_INBOUND_WEBHOOK_TOPIC.getTopic()}",
      groupId = "rcs-inbound-webhook"
  )
  public void sendRcsInboundWebhook(final RcsInboundTicket record) {
    final var endpoints =
        rcsWebhookService.getEnabledRcsWebhookEndpoints(record.productId(), RcsWebhookEventType.MESSAGE_INBOUND_FEEDBACK);
    final var requestBody = RcsInboundWebhookRequest.toRcsInboundWebhookRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      rcsWebhookClient.sendWithoutResponse(endpoint.url(), requestBody);
    }

    log.info("Completed to send RCS inbound webhook. record: {}", record);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_SEEN_WEBHOOK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_SEEN_WEBHOOK_TOPIC.getTopic()}",
      groupId = "rcs-seen-webhook"
  )
  public void sendRcsSeenWebhook(final RcsRecordResult record) {
    final var endpoints =
        rcsWebhookService.getEnabledRcsWebhookEndpoints(record.productId(), RcsWebhookEventType.MESSAGE_SEEN_FEEDBACK);
    final var requestBody = RcsSeenWebhookRequest.toRcsSeenWebhookRequest(record);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      rcsWebhookClient.sendWithoutResponse(endpoint.url(), requestBody);
    }

    log.info("Completed to send RCS seen webhook. record: {}", record);
  }


  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_INBOUND_WEBHOOK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.WhatsAppTicketTopic).WHATSAPP_INBOUND_WEBHOOK_TOPIC.getTopic()}",
      groupId = "whatsapp-inbound-webhook")
  public void sendWhatsAppInboundWebhook(final WhatsAppInboundTicket ticket) {
    final var endpoints = whatsAppWebhookService.getEnabledEndpoints(ticket.productId(), WhatsAppWebhookEventType.MESSAGE_INBOUND_FEEDBACK);
    final var requestBody = WhatsAppInboundWebhookRequest.toWhatsAppInboundWebhookRequest(ticket);

    for (final var endpoint : ListUtils.emptyIfNull(endpoints)) {
      whatsAppClient.sendWithResponse(endpoint.url(), requestBody);
    }

    log.info("Completed to send WhatsApp inbound webhook. ticket: {}", ticket);
  }

  public void publishRcsDeliveryReportFeedback(
      final InfobipRcsDeliveryReportEvent event
  ) {
    for (var report : event.results()) {
      final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic(), report);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void publishRcsSeenFeedback(final InfobipRcsSeenEvent event) {
    for (var report : event.results()) {
      final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_SEEN_FEEDBACK_TOPIC.getTopic(), report);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void publishRcsInboundFeedback(final InfobipRcsInboundEvent event) {
    for (var report : event.results()) {
      final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_INBOUND_FEEDBACK_TOPIC.getTopic(), report);

      result.handleAsync(WebhookApiService::handleResponse);
    }
  }

  public void publishRcsTrackingFeedback(final InfobipRcsTrackingEvent event) {
    final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_TRACKING_FEEDBACK_TOPIC.getTopic(), event);

    result.handleAsync(WebhookApiService::handleResponse);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_DELIVERY_REPORT_FEEDBACK_TOPIC.getTopic()}",
      groupId = "rcs-delivery-report"
  )
  public void updateRcsDeliveryReport(final InfobipRcsDeliveryReport report) {
    final var dto = toDeliveryReportDto(report);

    final var record = switch (dto.status()) {
      case DELIVERED -> rcsRecordService.updateRecordStatusAsDelivered(dto);
      case DELIVERY_FAILED -> rcsRecordService.updateRecordStatusAsDeliveryFailed(dto);
      default -> {
        log.info("Failed to update RCS delivery report. report: {}", report);
        yield null;
      }
    };

    if (record != null) {
      final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_DELIVERY_REPORT_WEBHOOK_TOPIC.getTopic(), record);
      result.handleAsync(WebhookApiService::handleResponse);

      log.info("Completed to update RCS delivery report. report: {}", report);
    }
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_SEEN_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_SEEN_FEEDBACK_TOPIC.getTopic()}",
      groupId = "rcs-message-seen")
  public void updateRcsSeen(final InfobipRcsSeen event) {
    final var updateRcsRecordSeen = UpdateRcsRecordSeenDto.builder()
        .vendorMessageId(event.messageId())
        .seenAt(event.seenAt())
        .build();

    var record = rcsRecordService.updateRecordSeen(updateRcsRecordSeen);

    final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_SEEN_WEBHOOK_TOPIC.getTopic(), record);
    result.handleAsync(WebhookApiService::handleResponse);
    log.info("Completed to update RCS seen event. event: {}", event);
  }

  @KafkaListener(
      id = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_INBOUND_FEEDBACK_TOPIC.getTopic() + '-listener'}",
      topics = /* language=SpEL */ "#{T(com.hmg.notification.base.common.ticket.topic.RcsWebhookTicketTopic).RCS_INBOUND_FEEDBACK_TOPIC.getTopic()}",
      groupId = "rcs-message-inbound")
  public void updateRcsInbound(final InfobipRcsInbound event) {
    try {
      final var record = rcsRecordService.getRecordByVendorMessageId(event.pairedMessageId());

      final var messageJson = objectMapper.writeValueAsString(event.message());
      final var price = Optional.ofNullable(event.price());
      final var totalMessagePrice = price.map(InfobipRcsInboundPrice::pricePerMessage).orElse(null);
      final var currency = price.map(InfobipRcsInboundPrice::currency).orElse(null);
      final var trafficType = price.map(InfobipRcsInboundPrice::trafficType).orElse(null);

      final var createInboundRecord = CreateRcsInboundMessageDto.of(
          record.productId(),
          record.applicationId(),
          record.entryId(),
          record.recordId(),
          event.sender(),
          event.to(),
          event.messageId(),
          messageJson,
          event.receivedAt(),
          totalMessagePrice,
          currency,
          trafficType
      );

      rcsRecordService.createInboundMessage(createInboundRecord);

      var ticket = RcsInboundTicketDto.builder()
          .productId(record.productId())
          .entryId(record.entryId())
          .templateId(record.templateId())
          .sender(record.sender())
          .receiverNumber(record.recipientNumber())
          .message(event.message())
          .idempotencyKey(record.idempotencyKey())
          .trackingKey(record.trackingKey())
          .build();

      final var result = kafkaTemplate.send(RcsWebhookTicketTopic.RCS_INBOUND_WEBHOOK_TOPIC.getTopic(), ticket);
      result.handleAsync(WebhookApiService::handleResponse);

      log.info("Completed to create RCS inbound message. event: {}", event);
    } catch (final Exception e) {
      log.error("Failed to create RCS inbound message. event: {}", event, e);
    }
  }

  private UpdateWhatsAppRecordDeliveryReportDto toDeliveryReportDto(final InfobipWhatsAppDeliveryReport report) {
    return UpdateWhatsAppRecordDeliveryReportDto.builder()
        .vendorMessageId(report.messageId())
        .status(report.status().groupId() == 3 ? WhatsAppRecordStatusType.DELIVERED : WhatsAppRecordStatusType.DELIVERY_FAILED)
        .vendorDeliveryResultCode(report.status().groupId() + ":" + report.status().id())
        .vendorDeliveryResultStatus(report.status().name())
        .vendorDeliveryErrorCode(report.error().groupId() + ":" + report.error().id())
        .vendorDeliveryErrorStatus(report.error().name())
        .totalMessageParts(report.messageCount().longValue())
        .totalMessagePrice(BigDecimal.valueOf(report.price().pricePerMessage()))
        .currency(report.price().currency())
        .failedReason(report.error().id() == 0 ? null : report.error().description())
        .doneAt(report.doneAt())
        .build();
  }
}
