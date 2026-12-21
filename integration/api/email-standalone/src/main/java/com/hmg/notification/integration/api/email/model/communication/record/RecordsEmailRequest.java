package com.hmg.notification.integration.api.email.model.communication.record;

import com.hmg.notification.base.common.api.pims.SearchRequestQuery;
import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Builder
@Validated
public record RecordsEmailRequest(
    @RequestParam(name = "from", required = false) @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
    @RequestParam(name = "to", required = false) @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
    @RequestParam(name = "recipient", required = false) @Email(message = "[Query Parameter] {recipient} must be email") String recipient,
    @RequestParam(name = "sender", required = false) @Email(message = "[Query Parameter] {sender} must be email") String sender,
    @RequestParam(name = "recordId", required = false) @Uuid(message = "[Query Parameter] {recordId} must be UUID") String recordId,
    @RequestParam(name = "status", required = false) @Enum(clazz = EmailRecordStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of record status(ex. REQUEST_FAILED)") String status,
    @RequestParam(name = "eventType", required = false) @Enum(clazz = AwsSesNotificationType.class, setDefaultValue = true, message = "[Query Parameter] {eventType} must be one of record status(ex. REQUEST_FAILED)") String eventType,
    @RequestParam(name = "templateId", required = false) @Uuid(message = "[Query Parameter] {templateId} must be UUID") String templateId,
    @RequestParam(name = "templateName", required = false) String templateName,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size
) implements SearchRequestQuery {

}
