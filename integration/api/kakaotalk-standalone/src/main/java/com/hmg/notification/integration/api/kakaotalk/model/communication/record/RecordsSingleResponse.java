package com.hmg.notification.integration.api.kakaotalk.model.communication.record;

import com.hmg.notification.base.common.api.privacy.Masking;
import com.hmg.notification.base.common.api.privacy.MaskingType;
import java.time.ZonedDateTime;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class RecordsSingleResponse {

  public String recordId;
  public Integer recordNumber;
  public @Masking(type = MaskingType.PHONE_NUMBER) String receiverNumber;
  public String billingKey;
  public String templateId;
  public String templateName;
  public String channelId;
  public String emphasizeType;
  public ZonedDateTime submittedAt;
  public ZonedDateTime requestedAt;
  public ZonedDateTime deliveredAt;
  public ZonedDateTime createdAt;
  public String createdBy;
  public String status;
  public String resultCode;
  public String failedReason;
}
