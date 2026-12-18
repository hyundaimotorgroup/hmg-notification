package com.hmg.notification.base.domain.email.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;

public record GetEmailRecordsDto(
    UUID applicationId,
    UUID entryId,
    ZonedDateTime from,
    ZonedDateTime to,
    Integer page,
    Integer size
) {

  public static GetEmailRecordsDto init(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to
  ) {
    return new GetEmailRecordsDto(applicationId, entryId, from, to, 0, 200);
  }

  public GetEmailRecordsDto next() {
    return new GetEmailRecordsDto(applicationId, entryId, from, to, page + 1, size);
  }
}
