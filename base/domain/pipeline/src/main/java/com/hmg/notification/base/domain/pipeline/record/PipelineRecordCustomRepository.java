package com.hmg.notification.base.domain.pipeline.record;

import com.hmg.notification.base.domain.pipeline.record.entity.PipelineRecordEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface PipelineRecordCustomRepository {

  Slice<PipelineRecordEntity> findSliceAll(Specification<PipelineRecordEntity> specification, Pageable pageable);
}