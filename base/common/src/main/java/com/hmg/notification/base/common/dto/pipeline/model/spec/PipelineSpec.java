package com.hmg.notification.base.common.dto.pipeline.model.spec;

import java.util.List;

public interface PipelineSpec extends PipelineMeta {

  List<? extends PipelineStep> steps();

}
