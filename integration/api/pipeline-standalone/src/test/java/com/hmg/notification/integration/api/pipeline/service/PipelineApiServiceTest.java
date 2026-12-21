package com.hmg.notification.integration.api.pipeline.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.pipeline.PipelineService;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PipelineException;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDetailDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordStepDto;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineSpecDetailDto;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineStepDetailDto;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineRecordResponse;
import com.hmg.notification.integration.api.pipeline.model.communication.PipelineSendReceiver;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.SendResult;

class PipelineApiServiceTest {

  private final PipelineService pipelineService;
  private final AdminService adminService;
  private final PipelineApiService pipelineApiService;

  public PipelineApiServiceTest() {
    adminService = mock(AdminService.class);
    pipelineService = mock(PipelineService.class);
    pipelineApiService = new PipelineApiService(pipelineService, adminService);
  }

  @Test
  void test_send() {
    final UUID productId = UUID.randomUUID();
    final UUID apiKey = UUID.randomUUID();
    final UUID pipelineId = UUID.randomUUID();
    final PipelineSendReceiver receiver = new PipelineSendReceiver("01012341234");
    final Map<String, String> parameters = new HashMap<>();

    final UUID kakaotalkApplicationId = UUID.randomUUID();
    final UUID kakaotalkTemplateId = UUID.randomUUID();
    final UUID smsApplicationId = UUID.randomUUID();
    final UUID smsTemplateId = UUID.randomUUID();
    final var pipelineSpec = PipelineSpecDetailDto.builder()
        .steps(Arrays.asList(
            PipelineStepDetailDto.builder()
                .notificationType(NotificationType.KAKAOTALK)
                .applicationId(kakaotalkApplicationId)
                .templateId(kakaotalkTemplateId)
                .build(),
            PipelineStepDetailDto.builder()
                .notificationType(NotificationType.SMS)
                .applicationId(smsApplicationId)
                .templateId(smsTemplateId)
                .build()
        ))
        .build();
    final var pipelineRecordId = UUID.randomUUID();
    CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
    SendResult<String, Object> sendResult = mock(SendResult.class);
    future.complete(sendResult);

    when(pipelineService.getPipeline(productId, pipelineId)).thenReturn(pipelineSpec);
    when(pipelineService.createPipelineRecord(any())).thenReturn(PipelineRecordDto.builder().id(pipelineRecordId).build());
    when(pipelineService.publishSendRequest(pipelineRecordId, productId, pipelineId, null, receiver.phoneNumber(), parameters, pipelineSpec.steps().get(0)))
        .thenReturn(future);

    var result = pipelineApiService.send(productId, apiKey, pipelineId, null, receiver, parameters);

    verify(pipelineService).getPipeline(productId, pipelineId);
    verify(pipelineService).createPipelineRecord(any());
    verify(pipelineService, times(2)).createPipelineRecordStep(any());
    verify(pipelineService).updatePipelineRecordStatus(eq(productId), eq(pipelineRecordId), eq(PipelineRecordStatus.IN_PROGRESS));
    verify(pipelineService).publishSendRequest(pipelineRecordId, productId, pipelineId, null, receiver.phoneNumber(), parameters, pipelineSpec.steps().get(0));

    Assertions.assertEquals(pipelineRecordId, result.id());
    Assertions.assertEquals(PipelineRecordStatus.IN_PROGRESS, result.pipelineRecordStatus());
  }

  @Test
  void test_send_kafka_failed() {
    final UUID productId = UUID.randomUUID();
    final UUID apiKey = UUID.randomUUID();
    final UUID pipelineId = UUID.randomUUID();
    final PipelineSendReceiver receiver = new PipelineSendReceiver("01012341234");
    final Map<String, String> parameters = new HashMap<>();

    final UUID kakaotalkApplicationId = UUID.randomUUID();
    final UUID kakaotalkTemplateId = UUID.randomUUID();
    final UUID smsApplicationId = UUID.randomUUID();
    final UUID smsTemplateId = UUID.randomUUID();
    final var pipelineSpec = PipelineSpecDetailDto.builder()
        .steps(Arrays.asList(
            PipelineStepDetailDto.builder()
                .notificationType(NotificationType.KAKAOTALK)
                .applicationId(kakaotalkApplicationId)
                .templateId(kakaotalkTemplateId)
                .build(),
            PipelineStepDetailDto.builder()
                .notificationType(NotificationType.SMS)
                .applicationId(smsApplicationId)
                .templateId(smsTemplateId)
                .build()
        ))
        .build();
    final var pipelineRecordId = UUID.randomUUID();
    CompletableFuture<SendResult<String, Object>> future = new CompletableFuture<>();
    future.completeExceptionally(new RuntimeException("Send failed"));

    when(pipelineService.getPipeline(productId, pipelineId)).thenReturn(pipelineSpec);
    when(pipelineService.createPipelineRecord(any())).thenReturn(PipelineRecordDto.builder().id(pipelineRecordId).build());
    when(pipelineService.publishSendRequest(pipelineRecordId, productId, pipelineId, null, receiver.phoneNumber(), parameters, pipelineSpec.steps().get(0)))
        .thenReturn(future);

    var result = pipelineApiService.send(productId, apiKey, pipelineId, null, receiver, parameters);

    verify(pipelineService).getPipeline(productId, pipelineId);
    verify(pipelineService).createPipelineRecord(any());
    verify(pipelineService, times(2)).createPipelineRecordStep(any());
    verify(pipelineService).updatePipelineRecordStatus(eq(productId), eq(pipelineRecordId), eq(PipelineRecordStatus.FAILED));
    verify(pipelineService).publishSendRequest(pipelineRecordId, productId, pipelineId, null, receiver.phoneNumber(), parameters, pipelineSpec.steps().get(0));

    Assertions.assertEquals(pipelineRecordId, result.id());
    Assertions.assertEquals(PipelineRecordStatus.FAILED, result.pipelineRecordStatus());
  }

  @Test
  void test_send_not_exist_pipeline() {
    final UUID productId = UUID.randomUUID();
    final UUID apiKey = UUID.randomUUID();
    final UUID pipelineId = UUID.randomUUID();
    final PipelineSendReceiver receiver = new PipelineSendReceiver("01012341234");
    final Map<String, String> parameters = new HashMap<>();

    when(pipelineService.getPipeline(productId, pipelineId)).thenThrow(PipelineException.of("Not found", ErrorType.PIPELINE_SPEC_LOAD_ERROR));

    Assertions.assertThrows(PipelineException.class, () -> pipelineApiService.send(productId, apiKey, pipelineId, null, receiver, parameters));
  }

  @Test
  void test_send_not_exist_pipeline_steps() {
    final UUID productId = UUID.randomUUID();
    final UUID apiKey = UUID.randomUUID();
    final UUID pipelineId = UUID.randomUUID();
    final PipelineSendReceiver receiver = new PipelineSendReceiver("01012341234");
    final Map<String, String> parameters = new HashMap<>();

    when(pipelineService.getPipeline(productId, pipelineId)).thenReturn(PipelineSpecDetailDto.builder().build());

    Assertions.assertThrows(PipelineException.class, () -> pipelineApiService.send(productId, apiKey, pipelineId, null, receiver, parameters));
  }

  @Test
  void test_getRecord_success() {
    // Given
    final UUID productId = UUID.randomUUID();
    final UUID recordId = UUID.randomUUID();
    final UUID apiKeyId = UUID.randomUUID();
    final UUID pipelineId = UUID.randomUUID();
    final String billingKey = "test-billing-key";
    final String receiverNumber = "01012341234";
    final Map<String, String> parameters = new HashMap<>();
    parameters.put("key1", "value1");
    parameters.put("key2", "value2");
    final ZonedDateTime createdAt = ZonedDateTime.now();
    final String createdBy = "system";

    final PipelineRecordStepDto step1 = PipelineRecordStepDto.builder()
        .id(1)
        .pipelineRecordId(recordId)
        .productId(productId)
        .pipelineId(pipelineId)
        .pipelineStepId(1L)
        .notificationType(NotificationType.KAKAOTALK)
        .applicationId(UUID.randomUUID())
        .templateId(UUID.randomUUID())
        .order(1L)
        .pipelineStepStatus(PipelineRecordStepStatus.DELIVERED)
        .build();

    final PipelineRecordStepDto step2 = PipelineRecordStepDto.builder()
        .id(2)
        .pipelineRecordId(recordId)
        .productId(productId)
        .pipelineId(pipelineId)
        .pipelineStepId(2L)
        .notificationType(NotificationType.SMS)
        .applicationId(UUID.randomUUID())
        .templateId(UUID.randomUUID())
        .order(2L)
        .pipelineStepStatus(com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus.PENDING)
        .build();

    final PipelineRecordDetailDto mockDetailDto = PipelineRecordDetailDto.builder()
        .id(recordId)
        .productId(productId)
        .apiKeyId(apiKeyId)
        .pipelineId(pipelineId)
        .billingKey(billingKey)
        .receiverNumber(receiverNumber)
        .parameters(parameters)
        .pipelineRecordStatus(PipelineRecordStatus.IN_PROGRESS)
        .pipelineRecordStepList(List.of(step1, step2))
        .createdAt(createdAt)
        .createdBy(createdBy)
        .build();

    when(pipelineService.getPipelineRecordDetail(productId, recordId)).thenReturn(mockDetailDto);

    // When
    final PipelineRecordResponse result = pipelineApiService.getRecord(productId, recordId);

    // Then
    verify(pipelineService).getPipelineRecordDetail(productId, recordId);

    Assertions.assertNotNull(result);
    Assertions.assertEquals(recordId.toString(), result.recordId());
    Assertions.assertEquals(pipelineId.toString(), result.pipelineId());
    Assertions.assertEquals(billingKey, result.billingKey());
    Assertions.assertEquals(receiverNumber, result.receiver().phoneNumber());
    Assertions.assertEquals(parameters, result.parameters());
    Assertions.assertEquals(PipelineRecordStatus.IN_PROGRESS, result.status());
    Assertions.assertEquals(2, result.steps().size());
    Assertions.assertEquals(createdAt, result.createdAt());
    Assertions.assertEquals(createdBy, result.createdBy());
  }

  @Test
  void test_getRecord_notFound() {
    // Given
    final UUID productId = UUID.randomUUID();
    final UUID recordId = UUID.randomUUID();

    when(pipelineService.getPipelineRecordDetail(productId, recordId)).thenReturn(null);

    // When & Then
    PipelineException exception = Assertions.assertThrows(
        PipelineException.class,
        () -> pipelineApiService.getRecord(productId, recordId)
    );

    verify(pipelineService).getPipelineRecordDetail(productId, recordId);
    Assertions.assertEquals(ErrorType.PIPELINE_RECORD_LOAD_ERROR, exception.getErrorType());
  }
}