package com.hmg.notification.base.common.dto.sms.model.template;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.setting.advertisement.SmsAdvertisementOptOutSettingResult;
import java.util.List;
import java.util.UUID;

public interface SmsTemplatePayload {

  Integer payloadId();

  UUID productId();

  UUID entryId();

  SmsType type();

  String title();

  String body();

  Boolean archived();

  List<? extends SmsPayloadAttachmentResult> attachments();

  SmsDeliveryType deliveryType();

  SmsAdvertisementOptOutSettingResult optOutSetting();
}
