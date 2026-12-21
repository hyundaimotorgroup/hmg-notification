package com.hmg.notification.integration.api.v2.rcs;

import com.hmg.notification.base.domain.admin.applications.rcs.RcsApplicationService;
import com.hmg.notification.base.send.rcs.RcsSendService;
import com.hmg.notification.base.send.rcs.model.communication.RcsRecipientDto;
import com.hmg.notification.base.send.rcs.model.communication.RcsSendContext;
import com.hmg.notification.integration.api.v2.rcs.model.RcsSendResponse;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RcsApiService {

  private final RcsApplicationService rcsApplicationService;
  private final RcsSendService rcsSendService;

  public RcsSendResponse sendSingle(
      final UUID applicationId,
      final UUID templateId,
      final String recipientNumber,
      final Map<String, String> parameters,
      final String trackingKey,
      final String idempotencyKey) {
    final var rcsApplication = rcsApplicationService.getFromId(applicationId);

    final var context = RcsSendContext.of(rcsApplication, templateId, trackingKey);
    final var recipient = RcsRecipientDto.of(recipientNumber, idempotencyKey, parameters);

    final var result = rcsSendService.sendSingleMessage(context, recipient);

    return RcsSendResponse.builder()
        .recordEntryId(result.entryId())
        .recordNumber(result.globalUniqueId())
        .templateId(templateId)
        .recipientNumber(recipientNumber)
        .status(result.status())
        .build();
  }
}