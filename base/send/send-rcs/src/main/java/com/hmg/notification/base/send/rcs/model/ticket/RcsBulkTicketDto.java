package com.hmg.notification.base.send.rcs.model.ticket;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.rcs.RcsApplicationResult;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsMessageMode;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsVendorTarget;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsTemplateResult;
import com.hmg.notification.base.common.ticket.ticket.enumerate.DlqStepType;
import com.hmg.notification.base.common.ticket.topic.RcsTicketTopic;
import com.hmg.notification.base.common.ticket.v2.BulkSendV2Ticket;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder(toBuilder = true)
public record RcsBulkTicketDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    UUID templateId,
    String templateName,
    RcsContent rcsContent,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    ZonedDateTime scheduledAt,
    SendType sendType,
    String credentialKey,
    String sender,
    RcsVendorTarget vendorTarget,
    String trackingKey,
    RcsMessageMode messageMode,
    List<RcsTicketDto> tickets,
    Long retryCount,
    String bulkId,
    DlqStepType dlqStepType) implements BulkSendV2Ticket {

  @Override
  public String getTopic() {
    return RcsTicketTopic.RCS_SEND_REQUEST.getTopic(dlqStepType);
  }

  /*
    requestClosedAt, submitClosedAt, scheduledAt are only used in bulk sending
   */
  public static RcsBulkTicketDto initializeSingleSendTicket(
      final RcsApplicationResult rcsApplication,
      final RcsTemplateResult rcsTemplate,
      final String trackingKey,
      final UUID entryId,
      final List<RcsTicketDto> tickets) {
    return RcsBulkTicketDto.builder()
        .productId(rcsApplication.productId())
        .applicationId(rcsApplication.applicationId())
        .entryId(entryId)
        .templateId(rcsTemplate.entryId())
        .templateName(rcsTemplate.name())
        .rcsContent(rcsTemplate.content())
        .sendType(SendType.SINGLE)
        .credentialKey(rcsApplication.vendorPayer().vendorId())
        .sender(rcsApplication.sender())
        .vendorTarget(RcsVendorTarget.INFOBIP)
        .trackingKey(trackingKey)
        .messageMode(RcsMessageMode.TEMPLATE)
        .retryCount(1L)
        .bulkId(null)
        .tickets(tickets)
        .dlqStepType(DlqStepType.INITIAL)
        .build();
  }
}
