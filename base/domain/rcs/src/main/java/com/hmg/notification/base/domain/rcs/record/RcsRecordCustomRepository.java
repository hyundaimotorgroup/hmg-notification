package com.hmg.notification.base.domain.rcs.record;

import com.hmg.notification.base.domain.rcs.record.model.entity.RcsRecordEntity;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface RcsRecordCustomRepository {

  Slice<RcsRecordEntity> findAll(Specification<RcsRecordEntity> spec, Set<String> sectors, Pageable pageable);
}
