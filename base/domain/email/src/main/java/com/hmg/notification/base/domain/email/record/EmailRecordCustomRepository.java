package com.hmg.notification.base.domain.email.record;

import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface EmailRecordCustomRepository {

  Slice<EmailRecordEntity> findAll(Specification<EmailRecordEntity> spec, Set<String> sectors, Pageable pageable);

  Page<EmailRecordEntity> findAll(Specification<EmailRecordEntity> spec, Pageable pageable);

  EmailRecordEntity findOne(Specification<EmailRecordEntity> spec);

  EmailRecordEntity findOne(Specification<EmailRecordEntity> spec, Set<String> sectors);
}
