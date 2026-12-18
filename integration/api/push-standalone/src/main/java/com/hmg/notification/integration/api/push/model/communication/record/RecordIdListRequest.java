package com.hmg.notification.integration.api.push.model.communication.record;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.hibernate.validator.constraints.UUID;

public record RecordIdListRequest(
    @NotNull(message = "[Request Body] {recordIds} must be given")
    @NotEmpty(message = "[Request Body] {recordIds} must be given")
    List<
        @NotNull(message = "[Request Body] element of {recordIds} must be given")
        @UUID(message = "[Request Body] element of {recordIds} must be UUID") String> recordIds) {

}
