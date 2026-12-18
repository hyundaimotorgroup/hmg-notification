package com.hmg.notification.base.domain.admin.product;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface ProductRepository extends JpaRepository<ProductEntity, UUID>, JpaSpecificationExecutor<ProductEntity> {

  ProductEntity findByIdAndEnabled(UUID productId, Boolean enabled);

  List<ProductEntity> findByEnabled(Boolean enabled);

  List<ProductEntity> findByIdInAndEnabled(List<UUID> id, Boolean enabled);

}
