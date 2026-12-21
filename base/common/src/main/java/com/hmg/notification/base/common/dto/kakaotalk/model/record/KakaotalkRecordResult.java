package com.hmg.notification.base.common.dto.kakaotalk.model.record;

import com.hmg.notification.base.common.support.Creatable;
import com.hmg.notification.base.common.support.Submittable;
import com.hmg.notification.base.common.support.Updatable;
import java.util.List;

public interface KakaotalkRecordResult extends KakaotalkRecord, Creatable, Updatable, Submittable {

  List<? extends KakaotalkRecordButton> buttons();

  KakaotalkRecordRepresentLink representLink();
}
