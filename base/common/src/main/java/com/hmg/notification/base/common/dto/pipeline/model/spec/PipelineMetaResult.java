package com.hmg.notification.base.common.dto.pipeline.model.spec;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.List;

public interface PipelineMetaResult extends PipelineMeta, Creatable, Updatable {

  PipelineSpecResult toSpec(List<? extends PipelineStepResult> steps);

}
