package com.hmg.notification.base.common.dto.sms.model.record;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import java.util.List;
import java.util.UUID;

public interface SmsRecord {

  Integer recordId();

  UUID productId();

  UUID applicationId();

  UUID entryId();

  Long collectorId();

  Long recordSequence();

  Integer payloadId();

  UUID templateId();

  String billingKey();

  String templateName();

  SmsType type();

  SmsDeliveryType deliveryType();

  String senderNumber();

  String recipientNumber();

  String optOutNumber();

  SmsOptOutType optOutType();

  SmsRecordStatusType status();

  String title();

  String body();

  List<Integer> attachmentIds();

  Integer countryCode();

  SmsTargetType requestTarget();

  String failedReason();

  String resultCode();

  Boolean ableToResend();

}
