package com.hmg.notification.base.common.dto.pipeline.model.spec;

import java.util.UUID;

public interface PipelineMeta {

  UUID pipelineId();

  UUID productId();

  String name();

  String description();

  Long size();

  Boolean enabled();

}
