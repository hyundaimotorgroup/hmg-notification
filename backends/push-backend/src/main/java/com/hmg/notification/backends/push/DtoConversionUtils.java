package com.hmg.notification.backends.push;

import com.hmg.notification.backends.push.model.dto.PushDeviceResultDto;
import com.hmg.notification.backends.push.model.dto.PushRecordEntryResultDto;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntry;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordEntryResult;
import com.hmg.notification.base.common.dto.push.model.record.PushRecordResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateEntryResult;
import com.hmg.notification.base.common.dto.push.model.template.PushTemplateWithPayloadsResult;
import com.hmg.notification.base.domain.push.device.model.dto.PushDeviceDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplatePayloadDetailDto;
import java.util.Map;

class DtoConversionUtils {

  static PushDeviceResult toResult(final PushDeviceDetailDto pushDevice) {
    return PushDeviceResultDto.builder()
        .deviceId(pushDevice.deviceId())
        .token(pushDevice.token())
        .applicationId(pushDevice.applicationId())
        .locale(pushDevice.locale())
        .platform(pushDevice.platform())
        .awsEndpointArn(pushDevice.awsEndpointArn())
        .model(pushDevice.model())
        .os(pushDevice.os())
        .osVersion(pushDevice.osVersion())
        .appVersion(pushDevice.appVersion())
        .createdAt(pushDevice.createdAt())
        .createdBy(pushDevice.createdBy())
        .updatedAt(pushDevice.updatedAt())
        .updatedBy(pushDevice.updatedBy())
        .build();
  }

  static PushRecordEntry toResult(final PushRecordEntryResult entry) {
    return PushRecordEntryResultDto.builder()
        .productId(entry.productId())
        .applicationId(entry.applicationId())
        .entryId(entry.entryId())
        .sendType(entry.sendType())
        .templateId(entry.templateId())
        .templateName(entry.templateName())
        .publishedAt(entry.publishedAt())
        .requestClosedAt(entry.requestClosedAt())
        .submitClosedAt(entry.submitClosedAt())
        .scheduledAt(entry.scheduledAt())
        .canceledAt(entry.canceledAt())
        .resentByRecordId(entry.resentByRecordId())
        .resendStatus(entry.resendStatus())
        .build();
  }

  static PushRecordResult toResult(final PushRecordResult record) {
    return PushRecordDetailDto.builder()
        .entryId(record.entryId())
        .recordId(record.recordId())
        .applicationId(record.applicationId())
        .locale(record.locale())
        .payload(record.payload())
        .deviceUuid(record.deviceUuid())
        .deviceId(record.deviceId())
        .alias(record.alias())
        .platform(record.platform())
        .token(record.token())
        .model(record.model())
        .os(record.os())
        .osVersion(record.osVersion())
        .appVersion(record.appVersion())
        .status(record.status())
        .submittedAt(record.submittedAt())
        .ableToResend(record.ableToResend())
        .build();
  }

  static PushTemplateWithPayloadsResult toResult(
      final PushTemplateEntryResult entry,
      final Map<String, PushTemplatePayloadDetailDto> localizedPayloads) {
    return PushTemplateDetailDto.builder()
        .productId(entry.productId())
        .applicationId(entry.applicationId())
        .entryId(entry.entryId())
        .name(entry.name())
        .description(entry.description())
        .defaultLocale(entry.defaultLocale())
        .isBasicMode(entry.isBasicMode())
        .tags(entry.tags())
        .localizedPayloads(localizedPayloads)
        .createdAt(entry.createdAt())
        .updatedBy(entry.createdBy())
        .updatedAt(entry.updatedAt())
        .updatedBy(entry.updatedBy())
        .build();
  }
}
