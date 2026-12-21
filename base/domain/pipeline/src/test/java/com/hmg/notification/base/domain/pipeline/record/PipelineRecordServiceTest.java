package com.hmg.notification.base.domain.pipeline.record;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordEntity;
import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordStepEntity;
import com.hmg.notification.base.domain.pipeline.record.model.InsertPipelineRecordDto;
import com.hmg.notification.base.domain.pipeline.record.model.InsertPipelineRecordStepDto;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.assertj.core.api.Assertions;
import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

class PipelineRecordServiceTest {

  private final PipelineRecordRepository pipelineRecordRepository;
  private final PipelineRecordStepRepository pipelineRecordStepRepository;
  private final PipelineRecordService pipelineRecordService;
  private static final TypeReference<Map<String, String>> MAP_STRING_STRING = new TypeReference<>() {
  };
  private final ObjectMapper objectMapper = new ObjectMapper();

  public PipelineRecordServiceTest() {
    pipelineRecordRepository = mock(PipelineRecordRepository.class);
    pipelineRecordStepRepository = mock(PipelineRecordStepRepository.class);
    pipelineRecordService = new PipelineRecordService(pipelineRecordRepository, pipelineRecordStepRepository);
  }

  @Test
  void test_createPipelineRecord() {
    final var pipelineRecordEntity = createPipelineRecordEntity();
    final var insertPipelineRecord = InsertPipelineRecordDto.builder()
        .productId(pipelineRecordEntity.getProductId())
        .apiKeyId(pipelineRecordEntity.getApiKeyId())
        .pipelineId(pipelineRecordEntity.getPipelineId())
        .receiverNumber(pipelineRecordEntity.getReceiverNumber())
        .parameters(objectMapper.readValue(pipelineRecordEntity.getParameters(), MAP_STRING_STRING))
        .pipelineRecordStatus(PipelineRecordStatus.valueOf(pipelineRecordEntity.getPipelineStatus()))
        .build();

    pipelineRecordEntity.setId(UUID.randomUUID());

    when(pipelineRecordRepository.save(any())).thenReturn(pipelineRecordEntity);

    final var pipelineResult = pipelineRecordService.createPipelineRecord(insertPipelineRecord);

    ArgumentCaptor<PipelineRecordEntity> argumentCaptor = ArgumentCaptor.forClass(PipelineRecordEntity.class);

    verify(pipelineRecordRepository).save(argumentCaptor.capture());

    Assertions.assertThat(argumentCaptor.getValue())
        .usingRecursiveComparison()
        .ignoringFields("createdAt", "updatedBy", "createdBy", "pipelineStatus", "updatedAt", "parameters")
        .isEqualTo(insertPipelineRecord);

    Assert.assertEquals(insertPipelineRecord.pipelineRecordStatus().name(), argumentCaptor.getValue().getPipelineStatus());
    Assert.assertEquals(objectMapper.writeValueAsString(insertPipelineRecord.parameters()), argumentCaptor.getValue().getParameters());

    Assertions.assertThat(pipelineResult)
        .usingRecursiveComparison()
        .ignoringFields("id")
        .isEqualTo(insertPipelineRecord);

    Assert.assertEquals(pipelineRecordEntity.getId(), pipelineResult.id());
  }

  @Test
  void test_getPipelineRecordWithSteps() {
    final var pipelineRecordEntity = createPipelineRecordEntity();
    pipelineRecordEntity.setId(UUID.randomUUID());

    final var pipelineRecordStepEntity1 = createPipelineRecordStepEntity(NotificationType.KAKAOTALK, 1L);
    final var pipelineRecordStepEntity2 = createPipelineRecordStepEntity(NotificationType.SMS, 2L);

    final var productId = pipelineRecordEntity.getProductId();
    final var pipelineRecordId = pipelineRecordEntity.getId();

    when(pipelineRecordRepository.findByIdAndProductId(pipelineRecordId, productId)).thenReturn(pipelineRecordEntity);
    when(pipelineRecordStepRepository.findByPipelineRecordId(pipelineRecordId)).thenReturn(Arrays.asList(pipelineRecordStepEntity1, pipelineRecordStepEntity2));

    var pipelineRecordDetailDto = pipelineRecordService.getPipelineRecordWithSteps(productId, pipelineRecordId);

    Assertions.assertThat(pipelineRecordDetailDto)
        .usingRecursiveComparison()
        .ignoringFields("pipelineRecordStepList", "pipelineRecordStatus", "parameters")
        .isEqualTo(pipelineRecordEntity);

    Assert.assertEquals(PipelineRecordStatus.valueOf(pipelineRecordEntity.getPipelineStatus()), pipelineRecordDetailDto.pipelineRecordStatus());
    Assert.assertEquals(objectMapper.readValue(pipelineRecordEntity.getParameters(), MAP_STRING_STRING), pipelineRecordDetailDto.parameters());

    final var firstStep = pipelineRecordDetailDto.pipelineRecordStepList().get(0);
    Assertions.assertThat(firstStep)
        .usingRecursiveComparison()
        .ignoringFields("notificationType", "pipelineStepStatus")
        .isEqualTo(pipelineRecordStepEntity1);

    Assert.assertEquals(PipelineRecordStepStatus.valueOf(pipelineRecordStepEntity1.getPipelineStepStatus()), firstStep.pipelineStepStatus());
    Assert.assertEquals(NotificationType.valueOf(pipelineRecordStepEntity1.getNotificationType()), firstStep.notificationType());

    final var secondStep = pipelineRecordDetailDto.pipelineRecordStepList().get(1);
    Assertions.assertThat(secondStep)
        .usingRecursiveComparison()
        .ignoringFields("notificationType", "pipelineStepStatus")
        .isEqualTo(pipelineRecordStepEntity2);

    Assert.assertEquals(PipelineRecordStepStatus.valueOf(pipelineRecordStepEntity2.getPipelineStepStatus()), secondStep.pipelineStepStatus());
    Assert.assertEquals(NotificationType.valueOf(pipelineRecordStepEntity2.getNotificationType()), secondStep.notificationType());
  }

  @Test
  void test_createPipelineRecordStep() {
    final var pipelineRecordStepEntity = createPipelineRecordStepEntity(NotificationType.SMS, 1L);
    final var insertPipelineRecordStep = InsertPipelineRecordStepDto.builder()
        .productId(pipelineRecordStepEntity.getProductId())
        .pipelineRecordId(pipelineRecordStepEntity.getPipelineRecordId())
        .productId(pipelineRecordStepEntity.getProductId())
        .pipelineId(pipelineRecordStepEntity.getPipelineId())
        .pipelineStepId(pipelineRecordStepEntity.getPipelineStepId())
        .notificationRecordId(pipelineRecordStepEntity.getNotificationRecordId())
        .notificationType(NotificationType.valueOf(pipelineRecordStepEntity.getNotificationType()))
        .applicationId(pipelineRecordStepEntity.getApplicationId())
        .templateId(pipelineRecordStepEntity.getTemplateId())
        .order(pipelineRecordStepEntity.getOrder())
        .pipelineStepStatus(PipelineRecordStepStatus.valueOf(pipelineRecordStepEntity.getPipelineStepStatus()))
        .build();

    pipelineRecordService.createPipelineRecordStep(insertPipelineRecordStep);

    ArgumentCaptor<PipelineRecordStepEntity> argumentCaptor = ArgumentCaptor.forClass(PipelineRecordStepEntity.class);
    verify(pipelineRecordStepRepository).save(argumentCaptor.capture());

    Assertions.assertThat(argumentCaptor.getValue())
        .usingRecursiveComparison()
        .ignoringFields("notificationType", "pipelineStepStatus", "updatedBy", "createdAt", "createdBy", "updatedAt")
        .isEqualTo(insertPipelineRecordStep);

    Assert.assertEquals(insertPipelineRecordStep.pipelineStepStatus().name(), argumentCaptor.getValue().getPipelineStepStatus());
    Assert.assertEquals(insertPipelineRecordStep.notificationType().name(), argumentCaptor.getValue().getNotificationType());
  }

  @Test
  void test_updatePipelineRecordStatus() {
    final UUID productId = UUID.randomUUID();
    final UUID pipelineRecordId = UUID.randomUUID();
    final PipelineRecordStatus pipelineStatus = PipelineRecordStatus.SUCCESS;
    final var pipelineRecordEntity = createPipelineRecordEntity();

    when(pipelineRecordRepository.findByIdAndProductId(pipelineRecordId, productId)).thenReturn(pipelineRecordEntity);

    pipelineRecordService.updatePipelineRecordStatus(productId, pipelineRecordId, pipelineStatus);

    ArgumentCaptor<PipelineRecordEntity> argumentCaptor = ArgumentCaptor.forClass(PipelineRecordEntity.class);

    verify(pipelineRecordRepository).findByIdAndProductId(pipelineRecordId, productId);
    verify(pipelineRecordRepository).save(argumentCaptor.capture());

    Assert.assertEquals(pipelineStatus.name(), argumentCaptor.getValue().getPipelineStatus());
  }

  @Test
  void test_getPipelineRecordStepResult_pipelineRecordId_is_null() {
    final NotificationType notificationType = NotificationType.KAKAOTALK;
    final UUID pipelineRecordId = null;
    final UUID notificationRecordId = UUID.randomUUID();
    final var pipelineRecordStepEntity = createPipelineRecordStepEntity(notificationType, 1L);

    when(pipelineRecordStepRepository.findByNotificationRecordIdAndNotificationType(notificationRecordId, notificationType.name())).thenReturn(pipelineRecordStepEntity);

    var pipelineRecordStep = pipelineRecordService.getPipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId);

    Assertions.assertThat(pipelineRecordStep)
        .usingRecursiveComparison()
        .ignoringFields("notificationType", "pipelineStepStatus")
        .isEqualTo(pipelineRecordStepEntity);

    Assert.assertEquals(PipelineRecordStepStatus.valueOf(pipelineRecordStepEntity.getPipelineStepStatus()), pipelineRecordStep.pipelineStepStatus());
    Assert.assertEquals(NotificationType.valueOf(pipelineRecordStepEntity.getNotificationType()), pipelineRecordStep.notificationType());
    verify(pipelineRecordStepRepository).findByNotificationRecordIdAndNotificationType(notificationRecordId, notificationType.name());
  }

  @Test
  void test_getPipelineRecordStepResult_notificationRecordId_is_null() {
    final NotificationType notificationType = NotificationType.KAKAOTALK;
    final UUID pipelineRecordId = UUID.randomUUID();
    final UUID notificationRecordId = null;
    final var pipelineRecordStepEntity = createPipelineRecordStepEntity(notificationType, 1L);

    when(pipelineRecordStepRepository.findByPipelineRecordIdAndNotificationType(pipelineRecordId, notificationType.name())).thenReturn(pipelineRecordStepEntity);

    var pipelineRecordStep = pipelineRecordService.getPipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId);

    Assertions.assertThat(pipelineRecordStep)
        .usingRecursiveComparison()
        .ignoringFields("notificationType", "pipelineStepStatus")
        .isEqualTo(pipelineRecordStepEntity);

    Assert.assertEquals(PipelineRecordStepStatus.valueOf(pipelineRecordStepEntity.getPipelineStepStatus()), pipelineRecordStep.pipelineStepStatus());
    Assert.assertEquals(NotificationType.valueOf(pipelineRecordStepEntity.getNotificationType()), pipelineRecordStep.notificationType());
    verify(pipelineRecordStepRepository).findByPipelineRecordIdAndNotificationType(pipelineRecordId, notificationType.name());
  }

  @ParameterizedTest
  @MethodSource("stepStatusStream")
  void test_updatePipelineRecordStepResult_REQUEST_SUBMITTED(int updateCount, PipelineRecordStepStatus stepStatus, UUID pipelineRecordId) {
    final NotificationType notificationType = NotificationType.KAKAOTALK;
    final UUID notificationRecordId = UUID.randomUUID();

    when(pipelineRecordStepRepository.updateStepStatusByRecordId(notificationType.name(),
        pipelineRecordId,
        notificationRecordId,
        PipelineRecordStepStatus.PENDING.name(),
        stepStatus.name())).thenReturn(1);
    when(pipelineRecordStepRepository.updateStepStatusByNotificationRecordId(notificationType.name(),
        notificationRecordId,
        PipelineRecordStepStatus.REQUEST_SUBMITTED.name(),
        stepStatus.name())).thenReturn(1);

    int result = pipelineRecordService.updatePipelineRecordStepResult(notificationType, pipelineRecordId, notificationRecordId, stepStatus.name());

    Assert.assertEquals(updateCount, result);

    switch (stepStatus) {
      case REQUEST_SUBMITTED, REQUEST_FAILED -> verify(pipelineRecordStepRepository).updateStepStatusByRecordId(notificationType.name(),
          pipelineRecordId,
          notificationRecordId,
          PipelineRecordStepStatus.PENDING.name(),
          stepStatus.name());
      case DELIVERED, DELIVERY_FAILED -> verify(pipelineRecordStepRepository).updateStepStatusByNotificationRecordId(notificationType.name(),
          notificationRecordId,
          PipelineRecordStepStatus.REQUEST_SUBMITTED.name(),
          stepStatus.name());
    }
  }

  private static Stream<Arguments> stepStatusStream() {
    return Stream.of(
        Arguments.of(0, PipelineRecordStepStatus.PENDING, null),
        Arguments.of(1, PipelineRecordStepStatus.REQUEST_SUBMITTED, UUID.randomUUID()),
        Arguments.of(1, PipelineRecordStepStatus.REQUEST_FAILED, UUID.randomUUID()),
        Arguments.of(1, PipelineRecordStepStatus.DELIVERED, null),
        Arguments.of(1, PipelineRecordStepStatus.DELIVERY_FAILED, null)
    );
  }

  private PipelineRecordEntity createPipelineRecordEntity() {
    return PipelineRecordEntity.of(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        null,
        null,
        "01012341234",
        objectMapper.writeValueAsString(Map.of("key1", "value1", "key2", "value2")),
        PipelineRecordStatus.PENDING
    );
  }

  private PipelineRecordStepEntity createPipelineRecordStepEntity(NotificationType notificationType, Long order) {
    return PipelineRecordStepEntity.of(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        1L,
        UUID.randomUUID(),
        notificationType,
        UUID.randomUUID(),
        UUID.randomUUID(),
        order,
        PipelineRecordStepStatus.REQUEST_SUBMITTED
    );
  }
}