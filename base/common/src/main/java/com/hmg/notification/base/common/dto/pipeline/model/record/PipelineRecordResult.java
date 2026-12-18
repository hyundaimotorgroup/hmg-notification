package com.hmg.notification.base.common.dto.pipeline.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.util.UUID;

public interface PipelineRecordResult {

  UUID recordId();

  PipelineRecordStatus status();
}
