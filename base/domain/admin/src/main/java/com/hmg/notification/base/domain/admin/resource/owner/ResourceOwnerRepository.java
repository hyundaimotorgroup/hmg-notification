package com.hmg.notification.base.domain.admin.resource.owner;

import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface ResourceOwnerRepository extends JpaRepository<ResourceOwnerEntity, Long> {

  List<ResourceOwnerEntity> findByResourceTypeAndVendor(
      ResourceType resourceType,
      VendorType vendor);

}
