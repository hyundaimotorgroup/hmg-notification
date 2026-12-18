package com.hmg.notification.integration.api.email.model.communication.record;

import com.hmg.notification.base.common.api.pims.SearchSingleRequestQuery;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Builder
@Validated
public record RecordEmailRequest(
    @RequestParam(name = "from", required = false) @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
    @RequestParam(name = "to", required = false) @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
    @RequestParam(name = "recordId") @Uuid(message = "[Query Parameter] {recordId} must be UUID") String recordId,
    @RequestParam(name = "recordNumber") @Positive(message = "[Query Parameter] {recordNumber} must be positive") Integer recordNumber
) implements SearchSingleRequestQuery {

}
