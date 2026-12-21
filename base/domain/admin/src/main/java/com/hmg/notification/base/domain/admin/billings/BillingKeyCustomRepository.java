package com.hmg.notification.base.domain.admin.billings;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface BillingKeyCustomRepository {

  Slice<BillingKeyEntity> findAllByProductIdAndBillingKey(
      Specification<BillingKeyEntity> specification, Pageable pageable);

}
