package com.hmg.notification.base.domain.push.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;

public record GetPushRecordsDto(
    UUID applicationId,
    UUID entryId,
    Integer recordId,
    ZonedDateTime from,
    ZonedDateTime to,
    Integer page,
    Integer size
) {

  public static GetPushRecordsDto init(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to
  ) {
    return new GetPushRecordsDto(applicationId, entryId, 0, from, to, 0, 2);
  }

  public GetPushRecordsDto next(Integer recordId) {
    return new GetPushRecordsDto(applicationId, entryId, recordId, from, to, page, size);
  }

}
