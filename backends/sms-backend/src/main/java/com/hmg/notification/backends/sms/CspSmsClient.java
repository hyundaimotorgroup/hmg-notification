package com.hmg.notification.backends.sms;

import com.hmg.notification.backends.sms.model.csp.CspSmsResponse;
import com.hmg.notification.backends.sms.model.nhn.OptOutedNumberPageResponse;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentRequest;
import com.hmg.notification.backends.sms.model.nhn.UploadAttachmentResponse;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import java.util.List;

public interface CspSmsClient {

  CspSmsResponse sendSmsMessage(
      final SmsApplicationResult application,
      final String billingKey,
      final String recipientNumber,
      final String body,
      final Boolean advertisement);

  CspSmsResponse sendLmsMessage(
      final SmsApplicationResult application,
      final String billingKey,
      final String recipientNumber,
      final String title,
      final String body,
      final Boolean advertisement);

  CspSmsResponse sendMmsMessage(
      final SmsApplicationResult application,
      final String billingKey,
      final String recipientNumber,
      final String title,
      final String body,
      final List<Integer> attachFileIdList,
      final Boolean advertisement);

  UploadAttachmentResponse uploadAttachment(final UploadAttachmentRequest uploadRequest);

  SmsTargetType getSmsTargetType();

  OptOutedNumberPageResponse getSmsOptOutedNumbers(
      final String optOutNumber,
      final String optOutedNumber,
      final Integer pageNum,
      final Integer pageSize);

  void addSmsOptOutedNumber(
      final String optOutNumber,
      final String optOutedNumber);

  void removeSmsOptOutedNumber(
      final String optOutNumber,
      final String auditUser,
      final String optOutedNumber);

}
