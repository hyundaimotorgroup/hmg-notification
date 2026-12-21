package com.hmg.notification.integration.api.send.model.communication.recipient;

import java.util.List;
import lombok.Builder;

@Builder
public record RecipientPageResponse<RECIPIENT_RESPONSE extends RecipientResponse>(
    List<RECIPIENT_RESPONSE> recipients, List<String> parameterKeys, Integer page, Integer size, Long totalItems) {

}