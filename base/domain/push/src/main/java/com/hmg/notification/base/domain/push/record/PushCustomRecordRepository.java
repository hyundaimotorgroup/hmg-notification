package com.hmg.notification.base.domain.push.record;

import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public interface PushCustomRecordRepository {

  Slice<PushRecordEntity> findAll(
      Specification<PushRecordEntity> specification,
      Set<String> sectors,
      Pageable pageable);

  PushRecordEntity findOne(Specification<PushRecordEntity> sepc, Set<String> sectors);
}
