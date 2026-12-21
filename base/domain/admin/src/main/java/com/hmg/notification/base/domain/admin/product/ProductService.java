package com.hmg.notification.base.domain.admin.product;

import com.hmg.notification.base.common.dto.admin.enumerate.ProductStatusType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.FullyQualifiedApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.ProductSpecs;
import com.hmg.notification.base.domain.admin.product.model.dto.UpdateProductMetaDto;
import com.hmg.notification.infra.datasource.rdbms.utils.SpecBuilder;
import jakarta.persistence.PersistenceException;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final ApiKeyRepository apiKeyRepository;
  private final FullyQualifiedApiKeyCustomRepository fullyQualifiedApiKeyCustomRepository;
  private final QuotaRepository quotaRepository;

  ProductService(
      @NonNull final ProductRepository productRepository,
      @NonNull final ApiKeyRepository apiKeyRepository,
      @NonNull final FullyQualifiedApiKeyCustomRepository fullyQualifiedApiKeyCustomRepository,
      @NonNull final QuotaRepository quotaRepository) {
    this.productRepository = productRepository;
    this.apiKeyRepository = apiKeyRepository;
    this.fullyQualifiedApiKeyCustomRepository = fullyQualifiedApiKeyCustomRepository;
    this.quotaRepository = quotaRepository;
  }

  private static ProductDetailDto toDetailDto(final ProductEntity entity) {
    return ProductDetailDto.builder()
        .productId(entity.getId())
        .name(entity.getName())
        .description(entity.getDescription())
        .phase(entity.getPhase())
        .status(EnumUtils.getEnumIgnoreCase(ProductStatusType.class, entity.getStatus()))
        .corpNo(entity.getCorpNo())
        .gmdmCode(entity.getGmdmCode())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  public static ApiKeyDetailDto toDetailDto(final ApiKeyEntity entity) {
    return ApiKeyDetailDto.builder()
        .apiKey(entity.getId())
        .productId(entity.getProductId())
        .applicationId(entity.getApplicationId())
        .enabled(entity.getEnabled())
        .createdAt(entity.getCreatedAt())
        .createdBy(entity.getCreatedBy())
        .updatedAt(entity.getUpdatedAt())
        .updatedBy(entity.getUpdatedBy())
        .build();
  }

  @Transactional
  public ProductDetailDto create(final CreateProductDto createProduct) {
    try {
      final var productEntity =
          ProductEntity.builder()
              .name(createProduct.name())
              .description(createProduct.description())
              .phase(createProduct.phase())
              .enabled(true)
              .status(ProductStatusType.INITIALIZING.name())
              .corpNo(createProduct.corpNo())
              .gmdmCode(createProduct.gmdmCode())
              .build();
      final var insertedEntity = productRepository.save(productEntity);

      return toDetailDto(insertedEntity);
    } catch (PersistenceException e) {
      log.debug("Product creation failed; createProduct: {}", createProduct, e);
      throw AdminException.of(
          "Failed to create new product; " + createProduct, ErrorType.ADMIN_PRODUCT_CREATING_ERROR);
    }
  }

  @Transactional
  public ProductDetailDto disable(final UUID productId) {
    try {
      final var apiKeys = apiKeyRepository.findAllByProductIdAndEnabled(productId, true);
      apiKeys.forEach(entity -> entity.setEnabled(false));
      apiKeyRepository.saveAll(apiKeys);

      final var disableEntity = productRepository.findById(productId).orElse(null);

      if (disableEntity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_LOAD_ERROR);
      }

      disableEntity.setEnabled(false);
      final var deletedEntity = productRepository.save(disableEntity);

      return toDetailDto(deletedEntity);
    } catch (PersistenceException e) {
      log.debug("Product deletion failed; productId: {}", productId, e);
      throw AdminException.of(
          "Failed to delete product of given productId; " + productId,
          ErrorType.ADMIN_PRODUCT_DISABLING_ERROR,
          e);
    }
  }

  @Transactional
  public ProductDetailDto updateMeta(
      final UUID productId, final UpdateProductMetaDto updateProduct) {
    try {
      final var productEntity = productRepository.findById(productId).orElse(null);

      if (productEntity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_LOAD_ERROR);
      }

      if (StringUtils.isNotBlank(updateProduct.name())) {
        productEntity.setName(updateProduct.name());
      }
      if (StringUtils.isNotBlank(updateProduct.description())) {
        productEntity.setDescription(updateProduct.description());
      }
      if (StringUtils.isNotBlank(updateProduct.corpNo())) {
        productEntity.setCorpNo(updateProduct.corpNo());
      }
      if (StringUtils.isNotBlank(updateProduct.gmdmCode())) {
        productEntity.setGmdmCode(updateProduct.gmdmCode());
      }
      final var savedProductEntity = productRepository.save(productEntity);

      return toDetailDto(savedProductEntity);
    } catch (PersistenceException e) {
      log.debug("Product update meta failed; updateProduct: {}", updateProduct);
      throw AdminException.of(
          "Failed to update product meta of given updateProduct: " + updateProduct,
          ErrorType.ADMIN_PRODUCT_UPDATING_META_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public UUID getApplicationIdFromApiKey(final UUID apiKey) {
    try {
      final var apiKeyDto = apiKeyRepository.findById(apiKey).orElse(null);

      if (apiKeyDto == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_KEY_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_KEY_LOAD_ERROR);
      }

      return apiKeyDto.getApplicationId();
    } catch (PersistenceException e) {
      log.debug("Product loading failed; apiKey: {}", apiKey.toString().substring(0, 8) + "****", e);
      throw AdminException.of(
          "Failed to get product of given apiKey",
          ErrorType.ADMIN_PRODUCT_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public ProductDetailDto getDetailFromId(final UUID productId) {
    try {
      final var entity = productRepository.findByIdAndEnabled(productId, true);
      if (Objects.isNull(entity)) {
        return null;
      }
      return toDetailDto(entity);
    } catch (PersistenceException e) {
      log.debug("Product loading failed; productId: {}", productId, e);
      throw AdminException.of(
          "Failed to get product of given productId; " + productId,
          ErrorType.ADMIN_PRODUCT_LOAD_ERROR,
          e);
    }
  }

  @Transactional
  public UUID addApiKey(final UUID productId, final UUID applicationId) {
    try {
      final var entity = ApiKeyEntity.builder()
          .productId(productId)
          .applicationId(applicationId)
          .enabled(false)
          .build();
      return apiKeyRepository.save(entity).getId();
    } catch (PersistenceException e) {
      log.debug("ApiKey addition failed; productId: {}", productId, e);
      throw AdminException.of(
          "Failed to add api key of given productId; " + productId,
          ErrorType.ADMIN_PRODUCT_KEY_ADDITION_ERROR,
          e);
    }
  }

  @Transactional
  public ApiKeyDetailDto updateApiKeyState(final UUID productId, final UUID apiKey, final Boolean enabled) {
    try {
      final var entity = apiKeyRepository.findByIdAndProductId(apiKey, productId);
      entity.setEnabled(enabled);
      final var storedEntity = apiKeyRepository.save(entity);

      return toDetailDto(storedEntity);
    } catch (PersistenceException e) {
      log.debug("ApiKey activation failed; productId: {}, apiKey: {}", productId, apiKey.toString().substring(0, 8) + "****", e);
      throw AdminException.of(
          "Failed to activate api key of given productId",
          ErrorType.ADMIN_PRODUCT_KEY_ADDITION_ERROR,
          e);
    }
  }

  @Transactional
  public UUID deleteApiKey(final UUID apiKey) {
    try {
      final var disableEntity = apiKeyRepository.findById(apiKey).orElse(null);

      if (disableEntity == null) {
        throw AdminException.of(ErrorType.ADMIN_PRODUCT_KEY_LOAD_ERROR.getMessage(), ErrorType.ADMIN_PRODUCT_KEY_LOAD_ERROR);
      }

      disableEntity.setEnabled(false);

      return apiKeyRepository.save(disableEntity).getId();
    } catch (PersistenceException e) {
      log.debug("ApiKey deletion failed; apiKey: {}", apiKey.toString().substring(0, 8) + "****", e);
      throw AdminException.of(
          "Failed to delete api key",
          ErrorType.ADMIN_PRODUCT_KEY_DELETION_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public boolean validateApiKey(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    try {
      return apiKeyRepository.existsByIdAndProductIdAndEnabled(apiKey, productId, true);
    } catch (PersistenceException e) {
      log.debug("ApiKey validation failed; apiKey: {}", apiKey.toString().substring(0, 8) + "****", e);
      throw AdminException.of(
          "Failed to validate apiKey", ErrorType.ADMIN_PRODUCT_KEY_VALIDATION_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public FullyQualifiedApiKeyDetailDto getApiKey(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    try {
      return fullyQualifiedApiKeyCustomRepository.getApiKey(productId, apiKey);
    } catch (PersistenceException e) {
      log.debug("ApiKey load failed; productId: {}, apiKey: {}", productId, apiKey.toString().substring(0, 8) + "****");
      throw AdminException.of(
          "Failed to get apiKey; productId=" + productId,
          ErrorType.ADMIN_PRODUCT_KEY_VALIDATION_ERROR,
          e
      );
    }
  }

  @Transactional(readOnly = true)
  public List<ApiKeyDetailDto> getApiKeys(final UUID productId) {
    try {
      return apiKeyRepository.findAllByProductIdAndEnabled(productId, true).stream()
          .map(ProductService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("ApiKey loading failed; productId: {}", productId, e);
      throw AdminException.of(
          "Failed to get api key list of given productId; " + productId,
          ErrorType.ADMIN_PRODUCT_KEYS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<ApiKeyDetailDto> getEnabledApiKeysFromApplicationId(final UUID applicationId) {
    try {
      var apiKeys = apiKeyRepository.findAllByApplicationIdAndEnabledIsTrue(applicationId);
      if (apiKeys == null) {
        apiKeys = List.of();
      }

      return apiKeys.stream()
          .map(ProductService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("ApiKey loading failed; applicationId: {}", applicationId, e);
      throw AdminException.of(
          "Failed to get api key list of given productId; " + applicationId,
          ErrorType.ADMIN_PRODUCT_KEYS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<ApiKeyDetailDto> getAllApiKeysFromApplicationId(final UUID applicationId) {
    try {
      var apiKeys = apiKeyRepository.findAllByApplicationId(applicationId);
      if (apiKeys == null) {
        apiKeys = List.of();
      }

      return apiKeys.stream()
          .map(ProductService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("ApiKey loading failed; applicationId: {}", applicationId, e);
      throw AdminException.of(
          "Failed to get api key list of given productId; " + applicationId,
          ErrorType.ADMIN_PRODUCT_KEYS_LOAD_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<ProductDetailDto> getAll(final List<UUID> productIds) {
    try {
      return productRepository.findByIdInAndEnabled(productIds, true).stream()
          .map(ProductService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Product loading all failed");
      throw AdminException.of(
          "Failed to get all product list", ErrorType.ADMIN_PRODUCTS_LOAD_ERROR, e);
    }
  }

  @Transactional(readOnly = true)
  public List<ProductDetailDto> getAll(final List<UUID> productIds, final String corpNo) {
    try {
      final var specs = SpecBuilder.builder(ProductEntity.class)
          .ifNonNull(productIds != null && !productIds.isEmpty() ? productIds : null, ProductSpecs::equalProductIds)
          .ifNonNull(corpNo, ProductSpecs::equalCorpNo)
          .ifNonNull(Boolean.TRUE, ProductSpecs::equalEnabled)
          .build();

      return productRepository.findAll(specs).stream()
          .map(ProductService::toDetailDto)
          .toList();
    } catch (PersistenceException e) {
      log.debug("Product loading all failed");
      throw AdminException.of(
          "Failed to get all product list", ErrorType.ADMIN_PRODUCTS_LOAD_ERROR, e);
    }
  }
}
