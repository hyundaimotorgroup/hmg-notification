package com.hmg.notification.integration.api.sms.model.communication.record;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import java.time.ZonedDateTime;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class RecordSingleResponse {

  public String recordId;
  public Integer recordNumber;
  public String type;
  public String deliveryType;
  public @Masking(type = MaskingType.PHONE_NUMBER) String recipientNumber;
  public String senderNumber;
  public String optOutNumber;
  public String templateId;
  public String templateName;
  public String billingKey;
  public ZonedDateTime submittedAt;
  public ZonedDateTime requestedAt;
  public ZonedDateTime deliveredAt;
  public ZonedDateTime createdAt;
  public String createdBy;
  public String status;
  public String resultCode;
  public String failedReason;
}
