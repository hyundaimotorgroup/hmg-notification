package com.hmg.notification.base.common.dto.push.model.record.ticket;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.PushTicketProgress;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface PushRecordTicketBuilder {

  PushRecordTicketBuilder productId(UUID productId);

  PushRecordTicketBuilder applicationId(UUID applicationId);

  PushRecordTicketBuilder entryId(UUID entryId);

  PushRecordTicketBuilder deviceId(UUID deviceId);

  PushRecordTicketBuilder alias(String alias);

  PushRecordTicketBuilder recordId(Long recordId);

  PushRecordTicketBuilder collectorId(Long collectorId);

  PushRecordTicketBuilder recordSequence(Long recordSequence);

  PushRecordTicketBuilder sectors(Set<String> sectors);

  PushRecordTicketBuilder parameters(Map<String, String> parameters);

  PushRecordTicketBuilder mode(SendMode mode);

  PushRecordTicketBuilder method(PushMessageMode method);


  PushRecordTicketBuilder locale(String locale);

  PushRecordTicketBuilder platform(PlatformType platform);

  PushRecordTicketBuilder token(String token);

  PushRecordTicketBuilder awsEndpointArn(String awsEndpointArn);

  PushRecordTicketBuilder deviceUuid(String deviceUuid);

  PushRecordTicketBuilder model(String model);

  PushRecordTicketBuilder os(String os);

  PushRecordTicketBuilder osVersion(String osVersion);

  PushRecordTicketBuilder appVersion(String appVersion);


  PushRecordTicketBuilder templateId(UUID templateId);

  PushRecordTicketBuilder payloadId(Integer payloadId);

  PushRecordTicketBuilder templateName(String templateName);

  PushRecordTicketBuilder payload(String payload);

  PushRecordTicketBuilder tags(Set<String> tags);

  PushRecordTicketBuilder awsMessageId(String awsMessageId);


  PushRecordTicketBuilder status(PushRecordStatusType status);

  PushRecordTicketBuilder requestedAt(ZonedDateTime requestedAt);

  PushRecordTicketBuilder submittedAt(ZonedDateTime submittedAt);

  PushRecordTicketBuilder failedAt(ZonedDateTime failedAt);

  PushRecordTicketBuilder failedReason(String failedReason);

  PushRecordTicketBuilder progress(PushTicketProgress progress);

  PushRecordTicketBuilder recordCreatedAt(ZonedDateTime recordCreatedAt);

  PushRecordTicketBuilder recordCreatedBy(String recordCreatedBy);

  PushRecordTicketBuilder recordUpdatedAt(ZonedDateTime recordUpdatedAt);

  PushRecordTicketBuilder recordUpdatedBy(String recordUpdatedBy);

  PushRecordTicket build();

}
