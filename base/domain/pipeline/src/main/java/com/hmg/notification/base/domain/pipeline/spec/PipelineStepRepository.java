package com.hmg.notification.base.domain.pipeline.spec;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface PipelineStepRepository extends JpaRepository<PipelineStepEntity, Long> {

  void deleteAllByProductIdAndPipelineId(UUID productId, UUID pipelineId);

  @Query("SELECT s FROM PipelineStepEntity s WHERE s.pipelineId IN :pipelineIds ORDER BY s.order ASC")
  List<PipelineStepEntity> findByPipelineIdIn(@Param("pipelineIds") Collection<UUID> pipelineIds);
}
