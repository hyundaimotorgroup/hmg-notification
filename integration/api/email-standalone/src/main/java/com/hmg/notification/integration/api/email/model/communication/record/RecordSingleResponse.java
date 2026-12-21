package com.hmg.notification.integration.api.email.model.communication.record;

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
  public @Masking(type = MaskingType.EMAIL) String recipientEmail;
  public @Masking(type = MaskingType.NAME) String recipientName;
  public String senderEmail;
  public String senderName;
  public String templateId;
  public String templateName;
  public ZonedDateTime submittedAt;
  public ZonedDateTime requestedAt;
  //    ZonedDateTime publishedAt;
  public ZonedDateTime openedAt;
  public ZonedDateTime deliveredAt;
  public ZonedDateTime createdAt;
  public String createdBy;
  public String status;
  public String eventType;
  public String resultCode;
  public String failedReason;
}
