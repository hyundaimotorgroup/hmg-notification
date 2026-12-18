package com.hmg.notification.integration.api.email.model.communication.send;

import java.util.List;
import lombok.Builder;

@Builder
public record SyncSendMultipleResponse(List<SyncSendSingleResponse> results) {

}
