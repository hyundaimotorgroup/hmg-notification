package com.hmg.notification.integration.api.push.service;

import com.hmg.notification.backends.push.PushService;
import com.hmg.notification.integration.api.push.model.communication.record.HistoryResponse;
import com.hmg.notification.integration.api.push.model.communication.record.RecordHistoryUpdateResponse;
import com.hmg.notification.integration.api.push.model.communication.record.UnreadRecordsCountResponse;
import io.micrometer.common.util.StringUtils;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.NonNull;
import org.springframework.stereotype.Service;

@Service
public class HistoryApiService {

  private final PushService service;

  HistoryApiService(@NonNull final PushService pushService) {
    this.service = pushService;
  }

  public List<HistoryResponse> search(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId,
      final String tagQuery) {
    var history = service.getRecordsOfDevice(
        applicationId,
        UUID.fromString(deviceId),
        tagQuery,
        30,
        0);

    return history.stream().map(CommunicationUtils::toResponse).toList();
  }

  public List<RecordHistoryUpdateResponse> markAsRead(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId,
      final List<String> recordEntryIds) {
    return service.markRecordsAsRead(
            applicationId,
            UUID.fromString(deviceId),
            recordEntryIds.stream().map(UUID::fromString).toList())
        .stream()
        .map(CommunicationUtils::toResponse)
        .toList();
  }

  public UnreadRecordsCountResponse countUnread(
      final UUID applicationId,
      final Set<String> sectors,
      final String deviceId, final String from, final String to) {
    final var inferredFrom = StringUtils.isBlank(from)
        ? ZonedDateTime.now().minusDays(1)
        : ZonedDateTime.parse(from);
    final var inferredTo = StringUtils.isBlank(to)
        ? ZonedDateTime.now()
        : ZonedDateTime.parse(to);

    var count = service.countUnreadRecords(applicationId, UUID.fromString(deviceId), inferredFrom, inferredTo);

    return UnreadRecordsCountResponse.builder().deviceId(deviceId).count(count).build();
  }
}
