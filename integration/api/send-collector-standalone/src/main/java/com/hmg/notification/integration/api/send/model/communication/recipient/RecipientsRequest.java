package com.hmg.notification.integration.api.send.model.communication.recipient;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Builder
@Validated
public record RecipientsRequest(
    @RequestParam(name = "groupId") @Uuid(message = "[Query Parameter] {groupId} must be UUID") String groupId,
    @RequestParam(name = "page", required = false) Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size,
    @RequestParam(name = "rowNumber", required = false) Integer rowNumber) {



}
