package com.hmg.notification.integration.consumer.sms.model;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.record.SmsRecordEntryResult;
import com.hmg.notification.base.domain.sms.record.model.dto.SafeSearchBySingleRecordEntryDto;
import com.hmg.notification.integration.consumer.sms.model.enumerate.RecordEntryFetchStatus;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import org.apache.commons.lang3.EnumUtils;

@Builder(access = AccessLevel.PRIVATE)
public record RecordEntryFetchDto(
    UUID productId,
    UUID applicationId,
    UUID entryId,
    SendType sendType,
    UUID templateId,
    String templateName,
    String senderNumber,
    SmsType type,
    SmsDeliveryType deliveryType,
    String optOutNumber,
    SmsOptOutType optOutType,
    MessageSizeLimitPolicy messageSizeLimitPolicy,
    ZonedDateTime publishedAt,
    ZonedDateTime requestClosedAt,
    ZonedDateTime submitClosedAt,
    RecordEntryFetchStatus recordEntryFetchStatus) {

  public static RecordEntryFetchDto of(
      final SmsRecordEntryResult entry,
      final RecordEntryFetchStatus failedReason) {
    return RecordEntryFetchDto.builder()
        .productId(entry.productId())
        .applicationId(entry.applicationId())
        .entryId(entry.entryId())
        .sendType(entry.sendType())
        .templateId(entry.templateId())
        .templateName(entry.templateName())
        .senderNumber(entry.senderNumber())
        .type(EnumUtils.getEnumIgnoreCase(SmsType.class, entry.type()))
        .deliveryType(entry.deliveryType())
        .messageSizeLimitPolicy(entry.messageSizeLimitPolicy())
        .publishedAt(entry.publishedAt())
        .requestClosedAt(entry.requestClosedAt())
        .submitClosedAt(entry.submitClosedAt())
        .recordEntryFetchStatus(failedReason)
        .build();
  }

  public static RecordEntryFetchDto of(
      final SafeSearchBySingleRecordEntryDto safeSearch,
      final RecordEntryFetchStatus failedReason) {
    return RecordEntryFetchDto.builder()
        .productId(safeSearch.productId())
        .entryId(safeSearch.recordEntryId())
        .recordEntryFetchStatus(failedReason)
        .build();
  }

}
