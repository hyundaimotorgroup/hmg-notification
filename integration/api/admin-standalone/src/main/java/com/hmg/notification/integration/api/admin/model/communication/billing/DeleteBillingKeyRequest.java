package com.hmg.notification.integration.api.admin.model.communication.billing;

import com.hmg.notification.base.common.constraints.annotation.Uuid;
import java.util.List;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
public record DeleteBillingKeyRequest(
    List<@Uuid(message = "[Request Body] {billingKeys} must be UUID") String> billingKeys
) {

}
