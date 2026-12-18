package com.hmg.notification.base.common.dto.rcs.record.crud;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import java.util.UUID;

public interface RcsSearchOption {

  String recipientNumber();

  String sender();

  UUID recordEntryId();

  RcsRecordStatusType status();

  UUID templateId();

  String templateName();
}
