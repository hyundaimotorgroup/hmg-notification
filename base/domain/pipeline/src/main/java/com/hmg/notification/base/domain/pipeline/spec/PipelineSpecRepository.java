package com.hmg.notification.base.domain.pipeline.spec;

import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface PipelineSpecRepository extends JpaRepository<PipelineSpecEntity, UUID> {

  @Query("SELECT spec FROM PipelineSpecEntity spec LEFT OUTER JOIN PipelineStepEntity ps ON spec.id = ps.pipelineId WHERE spec.productId = :productId AND spec.id = :pipelineId AND spec.enabled = TRUE")
  PipelineSpecEntity findByProductIdAndId(UUID productId, UUID pipelineId);

  Slice<PipelineSpecEntity> findByProductIdAndEnabledTrue(UUID productId, Pageable pageable);
}
