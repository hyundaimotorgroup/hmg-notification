package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RecordEntryPageResponse(
    List<RecordEntryResponse> entries, Integer page, Integer size, Boolean hasNext, Boolean hasPrevious) {

  public static RecordEntryPageResponse of(
      List<RecordEntryResponse> entries,
      Integer page,
      Integer size,
      Boolean hasNext,
      Boolean hasPrevious) {
    return RecordEntryPageResponse.builder()
        .entries(entries)
        .page(page)
        .size(size)
        .hasNext(hasNext)
        .hasPrevious(hasPrevious)
        .build();
  }
}
