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

public interface PushRecordTicket {

  UUID productId();

  UUID applicationId();

  UUID entryId();

  UUID deviceId();

  String alias();

  Long recordId();

  Long collectorId();

  Long recordSequence();

  Map<String, String> parameters();

  Set<String> sectors();

  SendMode mode();

  PushMessageMode method();


  String locale();

  PlatformType platform();

  String token();

  String awsEndpointArn();

  String deviceUuid();

  String model();

  String os();

  String osVersion();

  String appVersion();


  UUID templateId();

  Integer payloadId();

  String templateName();

  String payload();

  Set<String> tags();

  String awsMessageId();


  PushRecordStatusType status();

  ZonedDateTime requestedAt();

  ZonedDateTime submittedAt();

  ZonedDateTime failedAt();

  String failedReason();

  PushRecordTicket submitted();

  PushRecordTicket failed(String reason);

  PushTicketProgress progress();

  ZonedDateTime recordCreatedAt();

  String recordCreatedBy();

  ZonedDateTime recordUpdatedAt();

  String recordUpdatedBy();

  PushRecordTicketBuilder toBuilder();

}
