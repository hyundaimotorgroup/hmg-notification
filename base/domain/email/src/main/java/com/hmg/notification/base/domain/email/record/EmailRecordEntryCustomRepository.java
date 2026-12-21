package com.hmg.notification.base.domain.email.record;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

interface EmailRecordEntryCustomRepository {

  Slice<EmailRecordEntryEntity> findSliceAll(Specification<EmailRecordEntryEntity> specs, Pageable pageable);
}
