package com.hmg.notification.base.domain.sms.record;

import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface SmsRecordCustomRepository {

  Slice<SmsRecordEntity> findAll(
      Specification<SmsRecordEntity> specification,
      Set<String> sectors,
      Pageable pageable);

  SmsRecordEntity findOne(Specification<SmsRecordEntity> spec, Set<String> sectors);
}
