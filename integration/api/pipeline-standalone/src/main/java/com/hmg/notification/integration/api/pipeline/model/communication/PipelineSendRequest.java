package com.hmg.notification.integration.api.pipeline.model.communication;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.springframework.validation.annotation.Validated;

@Validated
public record PipelineSendRequest(
    String billingKey,
    @NotNull(message = "[Request Body] {receiver} must be given") PipelineSendReceiver receiver,
    Map<String, String> parameters
) {

}
