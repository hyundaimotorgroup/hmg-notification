package com.hmg.notification.integration.api.push.model.communication.template;

import java.util.Map;
import lombok.Builder;

@Builder
public record TemplatePayloadsResponse(Map<String, TemplatePayloadResponse> payloads) {

}
