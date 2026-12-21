package com.hmg.notification.base.domain.sms.pipeline.model.communication;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineSmsSendRequestTicket(
    UUID pipelineRecordId,
    UUID productId,
    UUID applicationId,
    UUID pipelineId,
    UUID templateId,
    String billingKey,
    String receiverNumber,
    String senderNumber,
    Map<String, String> parameters,
    Set<String> sectors
) {

}
