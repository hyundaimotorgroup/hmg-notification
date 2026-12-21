package com.hmg.notification.integration.api.admin.model.communication.applications;

import java.util.List;
import lombok.Builder;

@Builder
public record ApiKeyListResponse(List<String> apiKeys) {

}
