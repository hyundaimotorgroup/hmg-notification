package com.hmg.notification.integration.api.push.model.communication.device;

import java.util.List;
import lombok.Builder;

@Builder
public record DevicePageResponse(
    List<DeviceResponse> devices,
    Integer page,
    Integer size,
    Boolean hasNext,
    Boolean hasPrevious) {

}
