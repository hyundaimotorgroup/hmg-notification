package com.hmg.notification.base.domain.admin.billings;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnitPriceRepository extends JpaRepository<UnitPriceEntity, Long> {

  UnitPriceEntity findByRegionAndVendorAndApplicationTypeAndBillingType(
      ApplicationRegion region,
      VendorType vendorType,
      ApplicationType applicationType,
      BillingType billingType);

}
