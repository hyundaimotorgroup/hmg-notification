package com.hmg.notification.integration.api.push.model.communication.record;

import lombok.Builder;

@Builder
public record UnreadRecordsCountResponse(String deviceId, Long count) {

}
