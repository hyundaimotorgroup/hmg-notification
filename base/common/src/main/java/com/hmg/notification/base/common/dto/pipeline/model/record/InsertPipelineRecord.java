package com.hmg.notification.base.common.dto.pipeline.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import java.util.Map;
import java.util.UUID;

public interface InsertPipelineRecord {

  UUID id();

  UUID productId();

  UUID apiKeyId();

  UUID pipelineId();

  String pipelineName();

  String billingKey();

  String receiverNumber();

  Map<String, String> parameters();

  PipelineRecordStatus pipelineRecordStatus();

}
