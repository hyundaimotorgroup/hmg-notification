package com.hmg.notification.base.common.dto.email.model.record;

import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.dto.webhook.enumerate.AwsSesNotificationType;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public interface EmailRecord {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  Long collectorId();

  Long recordSequence();

  UUID templateId();

  Integer payloadId();

  Integer recordId();

  String fromEmail();

  String fromName();

  String toEmail();

  String toName();

  String templateName();

  String subject();

  String text();

  String html();

  String locale();

  EmailDeliveryType deliveryType();

  EmailRecordStatusType status();

  AwsSesNotificationType eventType();

  Long bulkRecordNumber();

  String resultCode();

  String primaryDeliveryFailedType();

  String secondaryDeliveryFailedType();

  String failedReason();

  ZonedDateTime failedAt();

  ZonedDateTime openedAt();

  Boolean ableToResend();

  List<? extends EmailRecordAttachment> attachments();
}
