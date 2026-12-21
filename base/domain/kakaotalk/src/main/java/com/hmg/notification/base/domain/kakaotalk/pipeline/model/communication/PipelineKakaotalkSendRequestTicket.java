package com.hmg.notification.base.domain.kakaotalk.pipeline.model.communication;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record PipelineKakaotalkSendRequestTicket(
    UUID pipelineRecordId,
    UUID productId,
    UUID applicationId,
    UUID pipelineId,
    UUID templateId,
    String billingKey,
    String receiverNumber,
    Map<String, String> parameters,
    Set<String> sectors
) {

}
