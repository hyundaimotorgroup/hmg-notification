package com.hmg.notification.base.domain.pipeline.spec;

import com.hmg.notification.base.common.dto.pipeline.model.spec.UpsertPipelineStep;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.PipelineException;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineMetaDetailDto;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineSpecDetailDto;
import com.hmg.notification.base.domain.pipeline.spec.model.PipelineStepDetailDto;
import jakarta.annotation.Nonnull;
import jakarta.persistence.PersistenceException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PipelineSpecService {

  private final PipelineMetaRepository metaRepository;
  private final PipelineStepRepository stepRepository;
  private final PipelineSpecRepository specRepository;

  PipelineSpecService(
      @NonNull final PipelineMetaRepository metaRepository,
      @NonNull final PipelineStepRepository stepRepository,
      @Nonnull final PipelineSpecRepository specRepository) {
    this.metaRepository = metaRepository;
    this.stepRepository = stepRepository;
    this.specRepository = specRepository;
  }

  @Transactional(readOnly = true)
  public PipelineSpecDetailDto findById(final UUID productId, final UUID pipelineId) {
    try {
      final var entity = specRepository.findByProductIdAndId(productId, pipelineId);
      if (entity == null) {
        throw PipelineException.of(
            "Pipeline specification by pipelineId '" + pipelineId + "' not found",
            ErrorType.PIPELINE_SPEC_LOAD_ERROR);
      }

      return entity.toDto();
    } catch (PersistenceException e) {
      log.debug("Failed to find pipeline specification by pipelineId; {}", productId, e);
      throw PipelineException.of(
          "Failed to find a pipeline specification; pipelineId=" + pipelineId,
          ErrorType.PIPELINE_SPECS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public Slice<PipelineSpecDetailDto> findAllByProductId(final UUID productId, final Pageable pageable) {
    try {
      final var slice = specRepository.findByProductIdAndEnabledTrue(productId, pageable);

      if (slice.isEmpty()) {
        return slice.map(entity -> toDetailDto(entity, List.of()));
      }

      final var pipelineIds = slice.getContent().stream()
          .map(PipelineSpecEntity::getId)
          .toList();

      final Map<UUID, List<PipelineStepDetailDto>> stepsByPipelineId = stepRepository
          .findByPipelineIdIn(pipelineIds)
          .stream()
          .map(PipelineStepEntity::toDto)
          .collect(Collectors.groupingBy(PipelineStepDetailDto::pipelineId));

      return slice.map(entity ->
          toDetailDto(entity, stepsByPipelineId.getOrDefault(entity.getId(), List.of())));
    } catch (PersistenceException e) {
      log.debug("Failed to find pipeline specifications; productId={}", productId, e);
      throw PipelineException.of(
          "Failed to find pipeline specifications by productId; " + productId,
          ErrorType.PIPELINE_SPECS_LOAD_ERROR,
          e);
    }
  }

  public PipelineMetaDetailDto insertMeta(
      final UUID productId,
      final String name,
      final String description,
      final Long size) {
    try {
      final var entity = PipelineMetaEntity.builder()
          .productId(productId)
          .name(name)
          .description(description)
          .size(size)
          .enabled(true)
          .build();
      final var insertedEntity = metaRepository.saveAndFlush(entity);

      return insertedEntity.toDto();
    } catch (PersistenceException e) {
      log.debug(
          "Failed to insert pipeline meta; productId={} name={} description={}",
          productId,
          name,
          description,
          e);
      throw PipelineException.of(
          "Failed to insert pipeline meta; productId=" + productId,
          ErrorType.PIPELINE_META_CREATING_ERROR,
          e);
    }
  }

  public PipelineMetaDetailDto updateMeta(
      final UUID productId,
      final UUID pipelineId,
      final String name,
      final String description,
      final Long size) {
    try {
      final var entity = metaRepository.findByProductIdAndId(productId, pipelineId);
      if (entity == null) {
        throw PipelineException.of(
            "Failed to load pipeline meta; pipelineId=" + pipelineId,
            ErrorType.PIPELINE_META_LOAD_ERROR);
      }
      entity.setName(name);
      entity.setDescription(description);
      entity.setSize(size);
      final var updatedEntity = metaRepository.saveAndFlush(entity);

      return updatedEntity.toDto();
    } catch (PersistenceException e) {
      log.debug("Failed to update pipeline meta; pipelineId={}", pipelineId, e);
      throw PipelineException.of(
          "Failed to update pipeline meta; pipelineId=" + pipelineId,
          ErrorType.PIPELINE_META_UPDATING_ERROR,
          e);
    }
  }

  public List<PipelineStepDetailDto> overwriteSteps(
      final UUID productId,
      final UUID pipelineId,
      final List<? extends UpsertPipelineStep> steps) {
    try {
      stepRepository.deleteAllByProductIdAndPipelineId(productId, pipelineId);
      final var entities = new ArrayList<PipelineStepEntity>();
      for (var i = 0; i < steps.size(); i++) {
        final var step = steps.get(i);
        if (!productId.equals(step.productId())) {
          throw PipelineException.of(
              "Step productId mismatch; expected=" + productId + " actual=" + step.productId(),
              ErrorType.PIPELINE_STEPS_CREATING_ERROR);
        }
        entities.add(PipelineStepEntity.of(i, pipelineId, step));
      }
      log.debug("steps: {}", steps);
      final var insertedEntities = stepRepository.saveAllAndFlush(entities);

      return Streams.of(insertedEntities).map(PipelineStepEntity::toDto).toList();
    } catch (PersistenceException e) {
      log.debug("Failed to insert pipeline steps; steps={}", steps, e);
      throw PipelineException.of(
          "Failed to insert pipeline steps; steps=" + steps,
          ErrorType.PIPELINE_STEPS_CREATING_ERROR,
          e);
    }
  }

  public void markAsDisabled(final UUID productId, final UUID pipelineId) {
    try {
      final var entity = metaRepository.findByProductIdAndId(productId, pipelineId);
      if (entity == null) {
        throw PipelineException.of(
            "Pipeline specification by pipelineId '" + pipelineId + "' not found",
            ErrorType.PIPELINE_SPEC_LOAD_ERROR);
      }
      entity.setEnabled(false);
      metaRepository.save(entity);
    } catch (PersistenceException e) {
      log.debug("Failed to delete pipeline specification; productId={}, pipelineId={}", productId, pipelineId, e);
      throw PipelineException.of(
          "Failed to delete pipeline specification; pipelineId=" + pipelineId,
          ErrorType.PIPELINE_META_CREATING_ERROR,
          e);
    }
  }

  private static PipelineSpecDetailDto toDetailDto(final PipelineSpecEntity entity, final List<PipelineStepDetailDto> steps) {
    return PipelineSpecDetailDto.builder()
        .pipelineId(entity.getId())
        .productId(entity.getProductId())
        .name(entity.getName())
        .description(entity.getDescription())
        .size(entity.getSize())
        .steps(steps)
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }
}
