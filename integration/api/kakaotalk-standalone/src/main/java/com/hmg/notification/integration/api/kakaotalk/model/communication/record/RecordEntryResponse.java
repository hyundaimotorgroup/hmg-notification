package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import java.time.ZonedDateTime;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RecordEntryResponse(
    String entryId,
    String sendType,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt
) {

  public static RecordEntryResponse of(
      String entryId,
      String sendType,
      ZonedDateTime publishedAt,
      ZonedDateTime requestClosedAt,
      ZonedDateTime submitClosedAt
  ) {
    return RecordEntryResponse.builder()
        .entryId(entryId)
        .sendType(sendType)
        .publishedAt(publishedAt)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .build();
  }

}
