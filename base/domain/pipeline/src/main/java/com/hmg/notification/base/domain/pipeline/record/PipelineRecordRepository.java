package com.hmg.notification.base.domain.pipeline.record;

import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PipelineRecordRepository extends JpaRepository<PipelineRecordEntity, UUID>,
    PipelineRecordCustomRepository {

  PipelineRecordEntity findByIdAndProductId(UUID pipelineRecordId, UUID productId);
}
