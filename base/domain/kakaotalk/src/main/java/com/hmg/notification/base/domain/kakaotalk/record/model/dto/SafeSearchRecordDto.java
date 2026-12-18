package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PROTECTED)
public record SafeSearchRecordDto(UUID applicationId, UUID recordEntryId, Integer recordId) {

  public static SafeSearchRecordDto of(UUID applicationId, UUID recordEntryId, Integer recordId) {
    return SafeSearchRecordDto.builder()
        .applicationId(applicationId)
        .recordEntryId(recordEntryId)
        .recordId(recordId)
        .build();
  }
}
