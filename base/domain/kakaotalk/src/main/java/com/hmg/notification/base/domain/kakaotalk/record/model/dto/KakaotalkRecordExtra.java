package com.hmg.notification.base.domain.kakaotalk.record.model.dto;

import com.hmg.notification.base.common.record.PhoneNumberBasedRecordIdentifier;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PROTECTED)
public record KakaotalkRecordExtra(
    String nhnRequestId,
    Long nhnRecipientSeq,
    String reason
) {

  public static KakaotalkRecordExtra of(PhoneNumberBasedRecordIdentifier recordIdentifier, String reason) {
    return KakaotalkRecordExtra.builder()
        .nhnRequestId(Optional.ofNullable(recordIdentifier).map(PhoneNumberBasedRecordIdentifier::requestId).orElse(null))
        .nhnRecipientSeq(Optional.ofNullable(recordIdentifier).map(PhoneNumberBasedRecordIdentifier::recipientSeq).orElse(null))
        .reason(reason)
        .build();
  }
}
