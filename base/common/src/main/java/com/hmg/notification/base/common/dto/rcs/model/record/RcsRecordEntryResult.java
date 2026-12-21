package com.hmg.notification.base.common.dto.rcs.model.record;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.UUID;

public interface RcsRecordEntryResult extends RcsRecordEntry, Creatable, Updatable {

  UUID entryId();

}