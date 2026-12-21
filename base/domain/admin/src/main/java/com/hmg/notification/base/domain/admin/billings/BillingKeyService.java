package com.hmg.notification.base.domain.admin.billings;

import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyProductProjection;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import com.hmg.notification.base.domain.admin.billings.model.dto.BillingKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.SafeSearchByBillingKeyDto;
import jakarta.persistence.PersistenceException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class BillingKeyService {

  private static final int LIMIT_BILLING_KEY = 30;

  private final AuditorAware<String> auditorAware;
  private final BillingKeyRepository billingKeyRepository;

  public BillingKeyService(
      @NonNull final AuditorAware<String> auditorAware,
      @NonNull final BillingKeyRepository billingKeyRepository) {
    this.auditorAware = auditorAware;
    this.billingKeyRepository = billingKeyRepository;
  }

  private static BillingKeyDetailDto toDetailDto(BillingKeyEntity insertedEntity) {
    return BillingKeyDetailDto.builder()
        .id(insertedEntity.getId())
        .productId(insertedEntity.getProductId())
        .billingKey(insertedEntity.getBillingKey())
        .description(insertedEntity.getDescription())
        .deleted(insertedEntity.getDeleted())
        .createdAt(insertedEntity.getCreatedAt())
        .createdBy(insertedEntity.getCreatedBy())
        .deletedAt(insertedEntity.getDeletedAt())
        .deletedBy(insertedEntity.getDeletedBy())
        .build();
  }

  @Transactional
  @RedisCacheable(key = /* language=SpEL */ "'billingKey:{' + #productId + '}:' + #billingKey", returnType = BillingKeyDetailDto.class, eviction = EvictionMode.REFRESH, global = true, ttl = 300)
  public BillingKeyResult register(
      final UUID productId,
      final String billingKey,
      final String description) {
    try {
      var entity = billingKeyRepository.findByProductIdAndBillingKey(
          productId, billingKey);

      if (entity != null) {
        if (entity.getDeleted()) {
          entity.setDeleted(false);
          var insertedEntity = billingKeyRepository.save(entity);
          return toDetailDto(insertedEntity);
        }
        throw AdminException.of(
            "Can't register duplicated billingKey; productId: " + productId + ", billingKey: " + billingKey,
            ErrorType.BILLING_KEY_DUPLICATED_ERROR
        );
      }

      int count = billingKeyRepository.countByProductIdAndDeleted(productId, false);
      if (count >= LIMIT_BILLING_KEY) {
        throw AdminException.of(
            "Can't register billing key over 30; productId: " + productId + ", billingKey: " + billingKey,
            ErrorType.BILLING_KEY_LIMIT_EXCEEDED_ERROR);
      }

      entity = BillingKeyEntity.builder()
          .productId(productId)
          .billingKey(billingKey)
          .description(description)
          .deleted(false)
          .build();
      var insertedEntity = billingKeyRepository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Billing key registration failed; productId: {}, billingKey: {}", productId, billingKey, e);
      throw AdminException.of(
          "Failed to register billing key; productId: " + productId + ", billingKey: " + billingKey,
          ErrorType.BILLING_KEY_CREATING_ERROR,
          e
      );
    }
  }

  @Transactional
  @RedisCacheable(key = /* language=SpEL */ "'billingKey:{' + #productId + '}*'", allEntries = true, global = true, eviction = EvictionMode.DROP)
  public void delete(
      final UUID productId,
      final List<UUID> billingKeyIds) {
    try {
      var entities = billingKeyRepository.findAllByIdInAndDeleted(billingKeyIds, false);

      if (CollectionUtils.isEmpty(entities)) {
        return;
      }

      var auditor = auditorAware.getCurrentAuditor().orElse("UNKNOWN");
      entities.forEach(entity -> entity.softDelete(auditor));
      billingKeyRepository.saveAll(entities);
    } catch (PersistenceException e) {
      log.error("Billing key deletion failed; productId: {}, billingKeyIds: {}", productId, billingKeyIds, e);
      throw AdminException.of(
          "Failed to delete billing key; productId: " + productId + ", billingKeyIds: " + billingKeyIds,
          ErrorType.BILLING_KEY_DISABLING_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public Slice<BillingKeyDetailDto> getBillingKeys(
      final SafeSearchByBillingKeyDto safeSearch) {
    try {
      var spec = SpecBuilder.builder(BillingKeyEntity.class)
          .ifNonNull(safeSearch.productId(), BillingKeySpecs::equalProductId)
          .ifNonNull(safeSearch.billingKey(), BillingKeySpecs::likeBillingKey)
          .ifNonNull(safeSearch.deleted(), BillingKeySpecs::equalDeleted)
          .build();

      var entities = billingKeyRepository.findAllByProductIdAndBillingKey(spec, safeSearch.pageRequest());

      return entities.map(BillingKeyService::toDetailDto);
    } catch (PersistenceException e) {
      log.error("Billing key loading failed; safeSearch: {}", safeSearch, e);
      throw AdminException.of(
          "Failed to load billing key;" + safeSearch,
          ErrorType.BILLING_KEY_LOAD_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  @RedisCacheable(key = /* language=SpEL */ "'billingKey:{' + #productId + '}:' + #billingKey", returnType = BillingKeyDetailDto.class, global = true, ttl = 300, readThrough = true)
  public BillingKeyResult getBillingKey(UUID productId, String billingKey) {
    try {
      var entity = billingKeyRepository.findByProductIdAndBillingKey(productId, billingKey);
      if (entity == null) {
        throw AdminException.of(
            "BillingKey " + billingKey + " is not registered",
            ErrorType.BILLING_KEY_NOT_REGISTERED_ERROR
        );
      }

      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Billing key loading failed; productId: {}; billingKey: {}", productId, billingKey, e);
      throw AdminException.of(
          "Failed to load billing key;" + productId + ", " + billingKey,
          ErrorType.BILLING_KEY_LOAD_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public List<BillingKeyProductProjection> getAllBillingKeys(Collection<UUID> productIds) {
    try {
      return billingKeyRepository.findAllByProductIdIn(productIds);
    } catch (PersistenceException e) {
      log.debug("Billing key loading failed; productIds: {};", productIds, e);
      throw AdminException.of(
          "Failed to load billing key;" + productIds,
          ErrorType.BILLING_KEY_LOAD_ERROR,
          e
      );
    }
  }

}
