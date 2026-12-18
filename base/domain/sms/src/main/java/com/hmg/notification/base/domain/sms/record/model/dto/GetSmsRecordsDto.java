package com.hmg.notification.base.domain.sms.record.model.dto;

import java.time.ZonedDateTime;
import java.util.UUID;

public record GetSmsRecordsDto(
    UUID applicationId,
    UUID entryId,
    ZonedDateTime from,
    ZonedDateTime to,
    Integer page,
    Integer size) {

  public static GetSmsRecordsDto init(
      UUID applicationId,
      UUID entryId,
      ZonedDateTime from,
      ZonedDateTime to) {
    return new GetSmsRecordsDto(applicationId, entryId, from, to, 0, 200);
  }

  public GetSmsRecordsDto next() {
    return new GetSmsRecordsDto(applicationId, entryId, from, to, page + 1, size);
  }

}
