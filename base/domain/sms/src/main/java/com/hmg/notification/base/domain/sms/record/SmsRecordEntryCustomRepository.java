package com.hmg.notification.base.domain.sms.record;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface SmsRecordEntryCustomRepository {

  Slice<SmsRecordEntryEntity> findSliceAll(Specification<SmsRecordEntryEntity> specification, Pageable pageable);

}
