package com.hmg.notification.base.domain.kakaotalk.record;

import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntity;
import com.hmg.notification.base.domain.kakaotalk.record.model.entity.KakaotalkRecordEntitySimpleImpl;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface KakaotalkRecordCustomRepository {

  Slice<KakaotalkRecordEntitySimpleImpl> findAll(
      Specification<KakaotalkRecordEntitySimpleImpl> spec,
      Set<String> sectors,
      Pageable pageable);

  KakaotalkRecordEntity findOne(Specification<KakaotalkRecordEntity> spec, Set<String> sectors);
}
