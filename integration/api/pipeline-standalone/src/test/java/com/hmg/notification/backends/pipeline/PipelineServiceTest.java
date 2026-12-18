package com.hmg.notification.backends.pipeline;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.pipeline.model.PipelineSendResultTicket;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.ticket.topic.PipelineSendRequestTicketTopic;
import com.hmg.notification.base.common.ticket.topic.PipelineSendResultTicketTopic;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.domain.kakaotalk.pipeline.model.communication.PipelineKakaotalkSendRequestTicket;
import com.hmg.notification.base.domain.pipeline.record.PipelineRecordService;
import com.hmg.notification.base.domain.pipeline.spec.PipelineSpecService;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineStepDetailDto;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

class PipelineServiceTest {

  private final PipelineSpecService specService;
  private final PipelineRecordService pipelineRecordService;
  private final KafkaTemplate<String, Object> kafkaTemplate;
  private final PipelineService pipelineService;

  @SuppressWarnings("unchecked")
  public PipelineServiceTest() {
    specService = mock(PipelineSpecService.class);
    pipelineRecordService = mock(PipelineRecordService.class);
    kafkaTemplate = mock(KafkaTemplate.class);
    pipelineService = new PipelineService(specService, pipelineRecordService, kafkaTemplate);
  }

  @Test
  void test_publishSendRequest() {
    final UUID productId = UUID.randomUUID();
    final UUID pipelineId = UUID.randomUUID();
    final String phoneNumber = "01012341234";
    final Map<String, String> parameters = new HashMap<>();

    final UUID kakaotalkApplicationId = UUID.randomUUID();
    final UUID kakaotalkTemplateId = UUID.randomUUID();
    final var step =
        PipelineStepDetailDto.builder()
            .notificationType(NotificationType.KAKAOTALK)
            .applicationId(kakaotalkApplicationId)
            .templateId(kakaotalkTemplateId)
            .build();
    final var pipelineRecordId = UUID.randomUUID();

    pipelineService.publishSendRequest(pipelineRecordId, productId, pipelineId, null, phoneNumber, parameters, step);

    ArgumentCaptor<Object> argumentCaptor = ArgumentCaptor.forClass(Object.class);
    verify(kafkaTemplate).send(eq(PipelineSendRequestTicketTopic.KAKAOTALK_SEND_REQUEST_TOPIC.getTopic()), argumentCaptor.capture());
    var ticket = (PipelineKakaotalkSendRequestTicket) argumentCaptor.getValue();

    Assertions.assertEquals(pipelineRecordId, ticket.pipelineRecordId());
    Assertions.assertEquals(productId, ticket.productId());
    Assertions.assertEquals(kakaotalkApplicationId, ticket.applicationId());
    Assertions.assertEquals(pipelineId, ticket.pipelineId());
    Assertions.assertEquals(kakaotalkTemplateId, ticket.templateId());
    Assertions.assertEquals(phoneNumber, ticket.receiverNumber());
    Assertions.assertEquals(parameters, ticket.parameters());
  }

  @Test
  void test_publishSendResult() {
    final var notificationType = NotificationType.SMS;
    final var notificationRecordId = UUID.randomUUID();
    final var status = SmsRecordStatusType.REQUEST_SUBMITTED.name();

    CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
    SendResult<String, Object> sendResult = mock(SendResult.class);
    future.complete(sendResult);

    when(kafkaTemplate.send(any(), any())).thenReturn(future);

    pipelineService.publishSendResult(notificationType, notificationRecordId, status);

    ArgumentCaptor<Object> argumentCaptor = ArgumentCaptor.forClass(Object.class);
    verify(kafkaTemplate).send(eq(PipelineSendResultTicketTopic.PIPELINE_SEND_RESULT_TOPIC.getTopic()), argumentCaptor.capture());
    var ticket = (PipelineSendResultTicket) argumentCaptor.getValue();

    Assertions.assertEquals(notificationType, ticket.notificationType());
    Assertions.assertEquals(notificationRecordId, ticket.recordId());
    Assertions.assertEquals(status, ticket.status());
  }

  @Test
  void test_getPipelineRecordStepResult() {
    final var notificationType = NotificationType.SMS;
    final var pipelineRecordId = UUID.randomUUID();
    final var notificationRecordId = UUID.randomUUID();

    pipelineService.getPipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId);

    verify(pipelineRecordService).getPipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId);
  }

  @Test
  void test_updatePipelineRecordStepResult() {
    final var notificationType = NotificationType.SMS;
    final var pipelineRecordId = UUID.randomUUID();
    final var notificationRecordId = UUID.randomUUID();
    final var status = SmsRecordStatusType.REQUEST_SUBMITTED.name();

    pipelineService.updatePipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId, status);

    verify(pipelineRecordService).updatePipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId, status);
  }
}