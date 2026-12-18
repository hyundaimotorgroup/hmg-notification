package com.hmg.notification.base.domain.pipeline.spec;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PipelineMetaRepository extends JpaRepository<PipelineMetaEntity, UUID> {

  PipelineMetaEntity findByProductIdAndId(UUID productId, UUID pipelineId);

}
