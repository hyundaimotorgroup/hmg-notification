package com.hmg.notification.base.domain.push.record;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.model.record.ticket.PushRecordTicket;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordHistoryDto;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;

@Builder
public record PushRecordSearchEntity(
//    @JsonProperty("_id")
    Long recordId,
    Long collectorId,
    Long recordSequence,
    UUID applicationId,
    UUID entryId,
    UUID deviceId,
    String token,
    String alias,
    String locale,
    @Enumerated(EnumType.STRING)
    PlatformType platform,
    @JsonRawValue
    @JsonDeserialize(using = AnythingToString.class)
    String payload,
    Boolean delivered,
    Boolean read,
    Boolean opened,
    ZonedDateTime deliveredAt,
    ZonedDateTime readAt,
    ZonedDateTime openedAt,
    Set<String> tags) {

  public static class AnythingToString extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser jp, DeserializationContext ctxt)
        throws IOException {
      JsonNode tree = ctxt.readTree(jp);
      return tree.toString();
    }
  }

  public static PushRecordSearchEntity of(final PushRecordTicket ticket) {
    return PushRecordSearchEntity.builder()
        .recordId(ticket.recordId())
        .collectorId(ticket.collectorId())
        .recordSequence(ticket.recordSequence())
        .entryId(ticket.entryId())
        .applicationId(ticket.applicationId())
        .deviceId(ticket.deviceId())
        .token(ticket.token())
        .alias(ticket.alias())
        .locale(ticket.locale())
        .platform(ticket.platform())
        .payload(ticket.payload())
        .delivered(false)
        .read(false)
        .opened(false)
        .deliveredAt(ticket.submittedAt())
        .tags(ticket.tags())
        .build();
  }

  public PushRecordHistoryDto toHistoryDto() {
    final PushRecordStatusType status;
    if (opened || read) {
      status = PushRecordStatusType.READ;
    } else {
      status = PushRecordStatusType.DELIVERED;
    }
    return PushRecordHistoryDto.builder()
//        .recordId(recordId)
        .entryId(entryId)
        .locale(locale)
        .deviceId(deviceId)
        .platform(platform)
        .payload(payload)
        .alias(alias)
        .token(token)
        .status(status)
        .deliveredAt(deliveredAt)
        .readAt(readAt)
        .openedAt(openedAt)
        .tags(tags)
        .build();
  }
}
