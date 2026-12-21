package com.hmg.notification.integration.api.pipeline.model.communication;

import com.hmg.notification.base.common.api.response.SingleResponse;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordStepDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.Builder;

@Builder
public record PipelineRecordResponse(
    String recordId,
    String pipelineId,
    String pipelineName,
    String billingKey,
    PipelineSendReceiver receiver,
    Map<String, String> parameters,
    PipelineRecordStatus status,
    List<PipelineStepRecordCommunication> steps,
    ZonedDateTime createdAt,
    String createdBy) implements SingleResponse<PipelineRecordResponse> {

  @Override
  public PipelineRecordResponse item() {
    return this;
  }

  @Builder
  public record PipelineStepRecordCommunication(
      NotificationType notificationType,
      String applicationId,
      String templateId,
      String recordId,
      PipelineRecordStepStatus status) {

    public static PipelineStepRecordCommunication of(final PipelineRecordStepDto stepDto) {
      return PipelineStepRecordCommunication.builder()
          .notificationType(stepDto.notificationType())
          .applicationId(Objects.toString(stepDto.applicationId(), null))
          .templateId(Objects.toString(stepDto.templateId(), null))
          .recordId(Objects.toString(stepDto.notificationRecordId(), null))
          .status(stepDto.pipelineStepStatus())
          .build();
    }
  }
}
