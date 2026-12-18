package com.hmg.notification.base.domain.admin.billings;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingRepository extends JpaRepository<BillingEntity, Long> {

  List<BillingEntity> findByBillingYearAndBillingMonth(
      Integer billingYear,
      Integer billingMonth);

  List<BillingEntity> findByProduct_IdAndBillingYearAndBillingMonth(
      UUID productId,
      Integer billingYear,
      Integer billingMonth);

  List<BillingEntity> findByProduct_NameAndBillingYearAndBillingMonth(
      String productName,
      Integer billingYear,
      Integer billingMonth);

  List<BillingEntity> findByBillingKeyAndBillingYearAndBillingMonth(
      String billingKey,
      Integer billingYear,
      Integer billingMonth);

}
