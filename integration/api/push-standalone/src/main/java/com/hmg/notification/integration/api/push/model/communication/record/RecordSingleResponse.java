package com.hmg.notification.integration.api.push.model.communication.record;

import java.time.ZonedDateTime;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class RecordSingleResponse {
  public Integer recordNumber;
  public String recordId;
  public String applicationId;
  public String applicationName;
  public String templateId;
  public String templateName;
  public String deviceId;
  public String alias;
  public String status;
  public ZonedDateTime submittedAt;
  public ZonedDateTime requestedAt;
  public ZonedDateTime deliveredAt;
  public ZonedDateTime createdAt;
  public ZonedDateTime failedAt;
  public String createdBy;
  public String failedReason;
}
