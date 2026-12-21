package com.hmg.notification.integration.api.admin.model.communication.whatsapp.record;

import com.hmg.notification.base.common.constraints.annotation.DateTime;
import com.hmg.notification.base.common.constraints.annotation.Enum;
import com.hmg.notification.base.common.constraints.annotation.PhoneNumber;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.record.WhatsAppSearchOption;
import jakarta.validation.constraints.NotNull;
import java.util.Optional;
import java.util.UUID;
import lombok.Builder;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestParam;

@Builder
@Validated
public record GetWhatsAppRecordSliceRequest(
    @RequestParam(name = "fromDate") @DateTime(message = "[Query Parameter] {fromDate} must be datetime") String fromDate,
    @RequestParam(name = "toDate") @DateTime(message = "[Query Parameter] {toDate} must be datetime") String toDate,
    @RequestParam(name = "recipientNumber", required = false) @PhoneNumber(message = "[Query Parameter] {recipientNumber} must be phone number") String recipientNumber,
    @RequestParam(name = "senderNumber", required = false) @PhoneNumber(message = "[Query Parameter] {senderNumber} must be phone number") String senderNumber,
    @RequestParam(name = "recordEntryId", required = false) @Uuid(message = "[Query Parameter] {recordEntryId} must be UUID") String recordEntryId,
    @RequestParam(name = "status", required = false) @Enum(clazz = WhatsAppRecordStatusType.class, setDefaultValue = true, message = "[Query Parameter] {status} must be one of record status(ex. REQUEST_FAILED)") String status,
    @RequestParam(name = "templateId", required = false) @Uuid(message = "[Query Parameter] {templateId} must be UUID") String templateId,
    @RequestParam(name = "templateName", required = false) String templateName,
    @RequestParam(name = "page") @NotNull(message = "[Query Parameter] {page} must be given") Integer page,
    @RequestParam(name = "size") @NotNull(message = "[Query Parameter] {size} must be given") Integer size) {

  record WhatsAppSearchOptionImpl(
      String recipient,
      String sender,
      UUID recordEntryId,
      WhatsAppRecordStatusType status,
      UUID templateId,
      String templateName) implements WhatsAppSearchOption {
  }

  public WhatsAppSearchOptionImpl toSearchOptions() {
    return new WhatsAppSearchOptionImpl(
        recipientNumber,
        senderNumber,
        Optional.ofNullable(recordEntryId).map(UUID::fromString).orElse(null),
        EnumUtils.getEnumIgnoreCase(WhatsAppRecordStatusType.class, status, null),
        Optional.ofNullable(templateId).map(UUID::fromString).orElse(null),
        templateName);
  }
}
