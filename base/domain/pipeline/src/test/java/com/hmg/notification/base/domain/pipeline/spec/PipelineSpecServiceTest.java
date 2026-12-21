package com.hmg.notification.base.domain.pipeline.spec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

class PipelineSpecServiceTest {

  private final PipelineMetaRepository metaRepository;
  private final PipelineStepRepository stepRepository;
  private final PipelineSpecRepository specRepository;
  private final PipelineSpecService specService;

  PipelineSpecServiceTest() {
    metaRepository = mock(PipelineMetaRepository.class);
    stepRepository = mock(PipelineStepRepository.class);
    specRepository = mock(PipelineSpecRepository.class);
    specService = new PipelineSpecService(metaRepository, stepRepository, specRepository);
  }

  @Test
  void findAllByProductId_emptySlice_returnsEmptySlice() {
    final UUID productId = UUID.randomUUID();
    final var pageable = PageRequest.of(0, 10);

    when(specRepository.findByProductIdAndEnabledTrue(productId, pageable))
        .thenReturn(new SliceImpl<>(List.of(), pageable, false));

    final var result = specService.findAllByProductId(productId, pageable);

    assertTrue(result.isEmpty());
    verify(stepRepository, never()).findByPipelineIdIn(anyCollection());
  }

  @Test
  void findAllByProductId_withSpecs() {
    final UUID productId = UUID.randomUUID();
    final UUID pipeline1Id = UUID.randomUUID();
    final UUID pipeline2Id = UUID.randomUUID();
    final var pageable = PageRequest.of(0, 10);

    final var spec1 = PipelineSpecEntity.builder()
        .id(pipeline1Id).productId(productId).name("Pipeline1").enabled(true).size(1L).build();
    final var spec2 = PipelineSpecEntity.builder()
        .id(pipeline2Id).productId(productId).name("Pipeline2").enabled(true).size(1L).build();

    final var step1 = PipelineStepEntity.builder()
        .pipelineId(pipeline1Id).notificationType(NotificationType.SMS).build();
    final var step2 = PipelineStepEntity.builder()
        .pipelineId(pipeline2Id).notificationType(NotificationType.KAKAOTALK).build();

    when(specRepository.findByProductIdAndEnabledTrue(productId, pageable))
        .thenReturn(new SliceImpl<>(List.of(spec1, spec2), pageable, false));
    when(stepRepository.findByPipelineIdIn(anyCollection()))
        .thenReturn(List.of(step1, step2));

    final var result = specService.findAllByProductId(productId, pageable);

    assertEquals(2, result.getContent().size());

    final var resultSpec1 = result.getContent().get(0);
    assertEquals(pipeline1Id, resultSpec1.pipelineId());
    assertEquals(1, resultSpec1.steps().size());
    assertEquals(NotificationType.SMS, resultSpec1.steps().get(0).notificationType());

    final var resultSpec2 = result.getContent().get(1);
    assertEquals(pipeline2Id, resultSpec2.pipelineId());
    assertEquals(1, resultSpec2.steps().size());
    assertEquals(NotificationType.KAKAOTALK, resultSpec2.steps().get(0).notificationType());
  }

}