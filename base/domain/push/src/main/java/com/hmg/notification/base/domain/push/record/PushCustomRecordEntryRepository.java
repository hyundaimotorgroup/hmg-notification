package com.hmg.notification.base.domain.push.record;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

interface PushCustomRecordEntryRepository {

  Slice<PushRecordEntryEntity> findSliceAll(Specification<PushRecordEntryEntity> specs, Pageable pageable);

}
