package com.hmg.notification.integration.api.v2.whatsapp;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.dto.whatsapp.model.communicate.WhatsAppBulkSendResult;
import com.hmg.notification.base.domain.admin.applications.whatsapp.WhatsAppApplicationService;
import com.hmg.notification.base.send.whatsapp.WhatsAppSendService;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppBulkSendSchedule;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppRecipientDto;
import com.hmg.notification.base.send.whatsapp.model.communication.WhatsAppSendContext;
import com.hmg.notification.base.send.whatsapp.model.ticket.WhatsAppTicketDto;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppBulkSendContinuousRequest;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppBulkSendInitialRequest;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppBulkSendResultDto;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppSendRequest;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppSendResponse;
import com.hmg.notification.integration.api.v2.whatsapp.communicate.WhatsAppSendResultDto;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class WhatsAppApiService {

  private final WhatsAppApplicationService applicationService;
  private final WhatsAppSendService sendService;

  WhatsAppSendResponse sendSingle(
      final UUID applicationId,
      final UUID templateId,
      final WhatsAppTemplateLanguage language,
      final WhatsAppSendRequest request) {
    final var application = applicationService.getFromId(applicationId);

    final var result = sendService.sendSingleMessage(
        WhatsAppSendContext.of(application, templateId, language, request.trackingKey()),
        WhatsAppRecipientDto.of(request.recipientNumber(), request.idempotencyKey(), request.parameter())
    );

    return WhatsAppSendResponse.builder()
        .recordEntryId(result.entryId())
        .recordNumber(result.globalUniqueId())
        .templateId(templateId)
        .recipientNumber(request.recipientNumber())
        .status(result.status())
        .build();
  }

  WhatsAppBulkSendResult sendBulkInitial(
      final UUID applicationId,
      final WhatsAppBulkSendInitialRequest request) {
    final var application = applicationService.getFromId(applicationId);
    final var schedule = request.toSchedule();
    final var recipients = toRecipientDtos(request.recipients());

    final var result = sendService.sendBulkInitialMessage(
        WhatsAppSendContext.of(application, UUID.fromString(request.templateId()),
            EnumUtils.getEnumIgnoreCase(WhatsAppTemplateLanguage.class, request.language()), request.trackingKey()),
        WhatsAppBulkSendSchedule.of(schedule.requestClosedAt(), schedule.submitClosedAt(), schedule.scheduledAt()),
        recipients);

    return new WhatsAppBulkSendResultDto(result.entryId(), result.templateId(), toSendResultDtos(result.tickets()));
  }

  WhatsAppBulkSendResult sendBulkContinuous(
      final UUID applicationId,
      final WhatsAppBulkSendContinuousRequest request) {
    final var application = applicationService.getFromId(applicationId);
    final var recipients = toRecipientDtos(request.recipients());

    final var result = sendService.sendBulkContinuousMessage(
        application,
        UUID.fromString(request.recordEntryId()),
        recipients);

    return new WhatsAppBulkSendResultDto(result.entryId(), result.templateId(), toSendResultDtos(result.tickets()));
  }

  private List<WhatsAppRecipientDto> toRecipientDtos(final List<WhatsAppSendRequest> recipients) {
    return recipients.stream()
        .map(r -> WhatsAppRecipientDto.of(r.recipientNumber(), r.idempotencyKey(), r.parameter()))
        .toList();
  }

  private List<WhatsAppSendResultDto> toSendResultDtos(final List<WhatsAppTicketDto> tickets) {
    return tickets.stream()
        .map(WhatsAppSendResultDto::of)
        .toList();
  }
}