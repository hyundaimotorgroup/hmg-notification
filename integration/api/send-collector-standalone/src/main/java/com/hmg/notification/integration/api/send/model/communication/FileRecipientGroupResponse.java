package com.hmg.notification.integration.api.send.model.communication;

import java.util.UUID;
import lombok.Builder;

@Builder
public record FileRecipientGroupResponse(UUID groupId, Long count) {

}
