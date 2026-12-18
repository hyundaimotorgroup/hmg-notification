package com.hmg.notification.base.common.dto.kakaotalk.model.record;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import java.util.UUID;

public interface KakaotalkRecordEntry {

  UUID productId();

  UUID entryId();

  UUID applicationId();

  SendType sendType();
}
