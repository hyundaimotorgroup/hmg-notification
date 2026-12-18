package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PACKAGE)
public record RecordPageResponse(
    List<RecordResponse> records, Integer page, Integer size, Boolean hasNext, Boolean hasPrevious) {

  public static RecordPageResponse of(
      List<RecordResponse> records,
      Integer page,
      Integer size,
      Boolean hasNext,
      Boolean hasPrevious) {
    return RecordPageResponse.builder()
        .records(records)
        .page(page)
        .size(size)
        .hasNext(hasNext)
        .hasPrevious(hasPrevious)
        .build();
  }
}
