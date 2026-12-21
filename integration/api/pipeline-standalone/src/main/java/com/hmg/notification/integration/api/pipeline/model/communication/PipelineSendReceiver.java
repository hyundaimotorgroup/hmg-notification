package com.hmg.notification.integration.api.pipeline.model.communication;

import lombok.Builder;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
public record PipelineSendReceiver(
    String phoneNumber
) {

}
