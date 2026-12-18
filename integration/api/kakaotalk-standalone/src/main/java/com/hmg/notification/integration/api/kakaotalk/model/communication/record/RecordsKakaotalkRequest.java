package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.PhoneNumber;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
public record RecordsKakaotalkRequest(
    @RequestParam(name = "from", required = false) @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
    @RequestParam(name = "to", required = false) @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
    @RequestParam(name = "recipient", required = false) @PhoneNumber(message = "[Query Parameter] {recipient} must be phone number") String recipient,
    @RequestParam(name = "sender", required = false) String sender,
    @RequestParam(name = "recordId", required = false) @Uuid(message = "[Query Parameter] {recordId} must be UUID") String recordId,
    @RequestParam(name = "status", required = false) @Enum(clazz = KakaotalkRecordStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of record status(ex. REQUEST_FAILED)") String status,
    @RequestParam(name = "templateId", required = false) @Uuid(message = "[Query Parameter] {templateId} must be UUID") String templateId,
    @RequestParam(name = "templateName", required = false) String templateName,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size
) {


}
