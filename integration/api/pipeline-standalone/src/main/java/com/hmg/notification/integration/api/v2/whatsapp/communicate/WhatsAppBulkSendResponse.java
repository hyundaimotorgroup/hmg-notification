package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppRecordStatusType;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppBulkSendResult;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppSendResult;
import java.util.List;
import java.util.UUID;
import org.apache.commons.lang3.stream.Streams;

public record WhatsAppBulkSendResponse(
    UUID recordEntryId,
    UUID templateId,
    List<WhatsAppRecipient> recipients) {

  public static WhatsAppBulkSendResponse of(final WhatsAppBulkSendResult bulkTicket) {
    return new WhatsAppBulkSendResponse(
        bulkTicket.entryId(),
        bulkTicket.templateId(),
        Streams.of(bulkTicket.tickets())
            .map(WhatsAppRecipient::of)
            .toList()
    );
  }

  record WhatsAppRecipient(
      Long recordNumber,
      String recipientNumber,
      WhatsAppRecordStatusType status) {

    public static WhatsAppRecipient of(final WhatsAppSendResult ticket) {
      return new WhatsAppRecipient(
          ticket.globalUniqueId(),
          ticket.recipientNumber(),
          ticket.status());
    }
  }

}
