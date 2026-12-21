package com.hmg.notification.base.domain.admin.billings;

import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyProductProjection;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BillingKeyRepository extends JpaRepository<BillingKeyEntity, UUID>, BillingKeyCustomRepository {

  BillingKeyEntity findByProductIdAndBillingKey(UUID productId, String billingKey);

  int countByProductIdAndDeleted(UUID productId, Boolean deleted);

  List<BillingKeyEntity> findAllByIdInAndDeleted(List<UUID> ids, Boolean deleted);

  boolean existsByProductIdAndBillingKey(UUID productId, String billingKey);

  @Query(value = """
    SELECT bk.id as id, bk.product_id as productId, bk.billing_key as billingKey, bk.description as description,
    bk.deleted as deleted, bk.created_at as createdAt, bk.created_by as createdBy, bk.deleted_at as deletedAt,
     bk.deleted_by as deletedBy, p.name as name
    FROM billing_keys bk JOIN products p ON bk.product_id = p.id
    WHERE p.id in (:ids)""", nativeQuery = true)
  List<BillingKeyProductProjection> findAllByProductIdIn(Collection<UUID> ids);
}
