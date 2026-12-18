package com.hmg.notification.base.common.dto.pipeline.model.spec;

import java.util.List;
import java.util.UUID;

public interface InsertPipelineSpec {

  UUID productId();

  String name();

  String description();

  List<? extends UpsertPipelineStep> steps();

}
