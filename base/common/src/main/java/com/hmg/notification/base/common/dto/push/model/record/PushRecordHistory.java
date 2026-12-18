package com.hmg.notification.base.common.dto.push.model.record;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

public interface PushRecordHistory {

  UUID entryId();

  Integer recordId();

  Long collectorId();

  Long recordSequence();

  UUID deviceId();

  String alias();

  String payload();

  PlatformType platform();

  String locale();

  String token();

  PushRecordStatusType status();

  ZonedDateTime deliveredAt();

  Set<String> tags();
}
