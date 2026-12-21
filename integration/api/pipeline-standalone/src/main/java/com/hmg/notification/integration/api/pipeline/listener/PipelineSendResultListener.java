package com.hmg.notification.integration.api.pipeline.listener;

import com.hmg.notification.backends.pipeline.PipelineService;
import com.hmg.notification.backends.pipeline.model.PipelineSendResultTicket;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStatus;
import com.hmg.notification.base.common.dto.admin.enumerate.PipelineRecordStepStatus;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordDetailDto;
import com.hmg.notification.base.domain.pipeline.record.model.PipelineRecordStepDto;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PipelineSendResultListener {

  private final PipelineService pipelineService;

  public PipelineSendResultListener(PipelineService pipelineService) {
    this.pipelineService = pipelineService;
  }

  @KafkaListener(
      topics = "#{T(com.hmg.notification.base.common.ticket.topic.PipelineSendResultTicketTopic).PIPELINE_SEND_RESULT_TOPIC.getTopic()}",
      groupId = "pipeline-send-result"
  )
  public void resolvePipelineResult(final PipelineSendResultTicket ticket) {
    log.info("Consumed pipeline send result ticket. PipelineSendResultTicket={}", ticket);
    int updateCount = pipelineService.updatePipelineRecordStepResult(ticket.notificationType(), ticket.pipelineRecordId(), ticket.recordId(), ticket.status());

    // If it has already been processed OR the message is not sent by pipeline
    if (updateCount == 0) {
      return;
    }

    final var pipelineRecordStep = pipelineService.getPipelineRecordStepResult(ticket.notificationType(), ticket.pipelineRecordId(), ticket.recordId());
    final var pipelineRecordDetail = pipelineService.getPipelineRecordDetail(pipelineRecordStep.productId(), pipelineRecordStep.pipelineRecordId());
    final var pipelineRecordStepStatus = PipelineRecordStepStatus.valueOf(ticket.status());
    final boolean isLastStep = confirmLastStep(pipelineRecordDetail.pipelineRecordStepList(), pipelineRecordStep);

    updatePipelineRecordStatus(isLastStep, pipelineRecordStep);

    if (!isLastStep && (PipelineRecordStepStatus.REQUEST_FAILED == pipelineRecordStepStatus
        || PipelineRecordStepStatus.DELIVERY_FAILED == pipelineRecordStepStatus)) {
      publishNextStep(pipelineRecordDetail, pipelineRecordStep);
    }
  }

  private void publishNextStep(final PipelineRecordDetailDto pipelineRecordDetail, final PipelineRecordStepDto currentStep) {
    var nextStep = pipelineRecordDetail.pipelineRecordStepList().get(currentStep.order().intValue() + 1);

    pipelineService.publishSendRequest(pipelineRecordDetail.id(),
        pipelineRecordDetail.productId(),
        pipelineRecordDetail.pipelineId(),
        pipelineRecordDetail.billingKey(),
        pipelineRecordDetail.receiverNumber(),
        pipelineRecordDetail.parameters(),
        nextStep
    );
  }

  /*
   * Updates the pipeline record status based on the status of the final pipeline step.
   * If at least one step is delivered or all steps have failed,
   * the overall pipeline status is updated accordingly.
   */
  private void updatePipelineRecordStatus(final boolean isLastStep, final PipelineRecordStepDto currentStep) {
    if (PipelineRecordStepStatus.DELIVERED == currentStep.pipelineStepStatus()) {
      pipelineService.updatePipelineRecordStatus(currentStep.productId(), currentStep.pipelineRecordId(), PipelineRecordStatus.SUCCESS);
    }

    if (isLastStep && (PipelineRecordStepStatus.REQUEST_FAILED == currentStep.pipelineStepStatus()
        || PipelineRecordStepStatus.DELIVERY_FAILED == currentStep.pipelineStepStatus())) {
      pipelineService.updatePipelineRecordStatus(currentStep.productId(), currentStep.pipelineRecordId(), PipelineRecordStatus.FAILED);
    }

  }

  private boolean confirmLastStep(final List<PipelineRecordStepDto> steps, final PipelineRecordStepDto step) {
    return step.order() == steps.size() - 1;
  }
}
