package com.hmg.notification.base.domain.admin.payer;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VendorPayerRepository extends JpaRepository<VendorPayerEntity, Long> {

  @Query(value = "SELECT * FROM vendor_payers WHERE " +
      "(:notificationType IS NULL OR notification_types LIKE CONCAT('%', :notificationType, '%')) AND " +
      "(:applicationRegion IS NULL OR application_regions LIKE CONCAT('%', :applicationRegion, '%'))",
      nativeQuery = true)
  List<VendorPayerEntity> findByFilters(
      @Param("notificationType") String notificationType,
      @Param("applicationRegion") String applicationRegion);
}
