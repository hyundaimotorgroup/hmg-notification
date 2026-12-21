package com.hmg.notification.base.domain.admin.product;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ApiKeyRepository extends JpaRepository<ApiKeyEntity, UUID> {

  ApiKeyEntity findByIdAndProductId(UUID id, UUID productId);

  List<ApiKeyEntity> findAllByProductIdAndEnabled(UUID productId, Boolean enabled);

  List<ApiKeyEntity> findAllByApplicationIdAndEnabledIsTrue(UUID productId);

  List<ApiKeyEntity> findAllByApplicationId(UUID productId);

  boolean existsByIdAndProductIdAndEnabled(UUID id, UUID productId, Boolean enabled);

  ApiKeyEntity findByIdAndProductIdAndEnabled(UUID id, UUID productId, Boolean enabled);
}
