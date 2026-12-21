package com.hmg.notification.base.domain.admin.billings;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.billings.model.dto.BillingHistoryDetailDto;
import com.hmg.notification.base.domain.admin.billings.model.dto.UnitPriceDetailDto;
import jakarta.persistence.PersistenceException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class BillingHistoryService {

  private final BillingRepository billingRepository;
  private final UnitPriceRepository unitPriceRepository;

  public BillingHistoryService(
      @NonNull final BillingRepository billingRepository,
      @NonNull final UnitPriceRepository unitPriceRepository) {
    this.billingRepository = billingRepository;
    this.unitPriceRepository = unitPriceRepository;
  }

  @Transactional(readOnly = true)
  public List<BillingHistoryDetailDto> findByMonth(
      final Integer year,
      final Integer month) {
    try {
      final var results = billingRepository.findByBillingYearAndBillingMonth(
          year,
          month);
      if (results == null) {
        return List.of();
      }

      return Streams.of(results)
          .map(BillingEntity::toDetailDto)
          .map(this::getUnitPriceOfBilling)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get billing history; " + month,
          ErrorType.BILLING_GET_HISTORY_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<BillingHistoryDetailDto> findByMonthAndProductId(
      final UUID productId,
      final Integer year,
      final Integer month) {
    try {
      final var results = billingRepository.findByProduct_IdAndBillingYearAndBillingMonth(
          productId,
          year,
          month);
      if (results == null) {
        return List.of();
      }

      return Streams.of(results)
          .map(BillingEntity::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get billing history; " + productId + ", " + month,
          ErrorType.BILLING_GET_HISTORY_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<BillingHistoryDetailDto> findByMonthAndProductName(
      final String productName,
      final Integer year,
      final Integer month) {
    try {
      final var results = billingRepository.findByProduct_NameAndBillingYearAndBillingMonth(
          productName,
          year,
          month);
      if (results == null) {
        return List.of();
      }

      return Streams.of(results)
          .map(BillingEntity::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get billing history; " + productName + ", " + month,
          ErrorType.BILLING_GET_HISTORY_ERROR,
          e);
    }
  }

  @Transactional(readOnly = true)
  public List<BillingHistoryDetailDto> findByMonthAndBillingKey(
      final String billingKey,
      final Integer year,
      final Integer month) {
    try {
      final var results = billingRepository.findByBillingKeyAndBillingYearAndBillingMonth(
          billingKey,
          year,
          month);
      if (results == null) {
        return List.of();
      }

      return Streams.of(results)
          .map(BillingEntity::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get billing history; " + billingKey + ", " + month,
          ErrorType.BILLING_GET_HISTORY_ERROR,
          e);
    }
  }

  public UnitPriceDetailDto createUnitPrice(
      final ApplicationRegion region,
      final VendorType vendor,
      final ApplicationType applicationType,
      final BillingType billingType,
      final String countryCode,
      final Float price,
      final String currency,
      final ZonedDateTime appliedFrom) {
    try {
      final var entity = UnitPriceEntity.builder()
          .region(region)
          .vendor(vendor)
          .applicationType(applicationType)
          .billingType(billingType)
          .countryCode(countryCode)
          .price(price)
          .currency(currency)
          .appliedFrom(appliedFrom)
          .build();

      final var insertedEntity = unitPriceRepository.save(entity);

      return insertedEntity.toDetailDto();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to insert unit price; " + String.join(
              ", ",
              region.name(),
              vendor.name(),
              applicationType.name(),
              billingType.name(),
              countryCode,
              price.toString(),
              currency),
          ErrorType.BILLING_INSERT_UNIT_PRICE_ERROR,
          e);
    }
  }

  public UnitPriceDetailDto updateUnitPrice(
      final Long id,
      final ApplicationRegion region,
      final VendorType vendor,
      final ApplicationType applicationType,
      final BillingType billingType,
      final String countryCode,
      final Float price,
      final String currency,
      final ZonedDateTime appliedFrom) {
    try {
      final var entity = unitPriceRepository.getReferenceById(id);
      entity.setRegion(region);
      entity.setVendor(vendor);
      entity.setApplicationType(applicationType);
      entity.setBillingType(billingType);
      entity.setCountryCode(countryCode);
      entity.setPrice(price);
      entity.setCurrency(currency);
      entity.setAppliedFrom(appliedFrom);

      final var updatedEntity = unitPriceRepository.save(entity);

      return updatedEntity.toDetailDto();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to update unit price; " + String.join(
              ", ",
              id.toString(),
              region.name(),
              vendor.name(),
              applicationType.name(),
              billingType.name(),
              countryCode,
              price.toString(),
              currency),
          ErrorType.BILLING_UPDATE_UNIT_PRICE_ERROR,
          e);
    }
  }

  public void deleteUnitPrice(final Long id) {
    try {
      unitPriceRepository.deleteById(id);
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to delete unit price; " + id,
          ErrorType.BILLING_DELETE_UNIT_PRICE_ERROR,
          e);
    }
  }

  public List<UnitPriceDetailDto> getAllUnitPrices() {
    try {
      final var entities = unitPriceRepository.findAll();

      return Streams.of(entities)
          .map(UnitPriceEntity::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get unit prices",
          ErrorType.BILLING_GET_UNIT_PRICES_ERROR,
          e);
    }
  }

  private BillingHistoryDetailDto getUnitPriceOfBilling(final BillingHistoryDetailDto history) {
    try {
      final var entity = unitPriceRepository.findByRegionAndVendorAndApplicationTypeAndBillingType(
          history.region(),
          history.vendor(),
          history.applicationType(),
          history.billingType());
      return history.toBuilder()
          .price(entity.getPrice().toString())
          .build();
    } catch (final PersistenceException e) {
      throw AdminException.of(
          "Failed to get unit price",
          ErrorType.BILLING_GET_UNIT_PRICES_ERROR,
          e);
    }
  }
}
