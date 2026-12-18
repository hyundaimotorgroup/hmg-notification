package com.hmg.notification.integration.api.sms.model.communication.record;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.PhoneNumber;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Builder
@Validated
public record RecordsSmsRequest(
    @RequestParam(name = "from", required = false) @DateTime(message = "[Query Parameter] {from} must be datetime") String from,
    @RequestParam(name = "to", required = false) @DateTime(message = "[Query Parameter] {to} must be datetime") String to,
    @RequestParam(name = "recipient", required = false) @PhoneNumber(message = "[Query Parameter] {recipient} must be phone number") String recipient,
    @RequestParam(name = "sender", required = false) @PhoneNumber(message = "[Query Parameter] {sender} must be phone number") String sender,
    @RequestParam(name = "optOutNumber", required = false) @PhoneNumber(message = "[Query Parameter] {optOutNumber} must be phone number") String optOutNumber,
    @RequestParam(name = "recordId", required = false) @Uuid(message = "[Query Parameter] {recordId} must be UUID") String recordId,
    @RequestParam(name = "status", required = false) @Enum(clazz = SmsRecordStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of record status(ex. REQUEST_FAILED)") String status,
    @RequestParam(name = "templateId", required = false) @Uuid(message = "[Query Parameter] {templateId} must be UUID") String templateId,
    @RequestParam(name = "templateName", required = false) String templateName,
    @RequestParam(name = "smsTypes", required = false) List<SmsType> smsTypes,
    @RequestParam(name = "billingKey", required = false) String billingKey,
    @RequestParam(name = "recordNumber", required = false) Integer recordNumber,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size
) {

}
