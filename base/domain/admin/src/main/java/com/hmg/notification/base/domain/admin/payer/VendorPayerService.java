package com.hmg.notification.base.domain.admin.payer;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendorPayerService {

  private final VendorPayerRepository repository;

  public VendorPayerService(final VendorPayerRepository repository) {
    this.repository = repository;
  }

  public List<? extends VendorPayerResult> getAll() {
    try {
      return Streams.of(repository.findAll())
          .map(VendorPayerService::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_FOUND_ERROR, e);
    }
  }

  public List<? extends VendorPayerResult> getByFilters(
      final NotificationType notificationType,
      final ApplicationRegion applicationRegion) {
    try {
      final var entities = repository.findByFilters(
          notificationType != null ? notificationType.name() : null,
          applicationRegion != null ? applicationRegion.name() : null);

      return Streams.of(entities)
          .map(VendorPayerService::toDetailDto)
          .toList();
    } catch (final PersistenceException e) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_FOUND_ERROR, e);
    }
  }

  public VendorPayerResult getById(final Long payerId) {
    try {
      final var entity = repository.findById(payerId);

      return entity.map(VendorPayerService::toDetailDto)
          .orElseThrow(() -> AdminException.of(ErrorType.VENDOR_PAYER_NOT_FOUND_ERROR));
    } catch (final PersistenceException e) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_LOAD_ERROR, e);
    }
  }

  @Transactional
  public VendorPayerResult insert(final VendorPayer vendorPayer) {
    try {
      final var entity = toEntity(vendorPayer);
      final var insertedEntity = repository.save(entity);

      return toDetailDto(insertedEntity);
    } catch (final PersistenceException e) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_CREATING_ERROR, e);
    }
  }

  @Transactional
  public VendorPayerResult update(final Long payerId, final VendorPayer vendorPayer) {
    try {
      final var entity = toEntity(payerId, vendorPayer);
      final var updatedEntity = repository.save(entity);

      return toDetailDto(updatedEntity);
    } catch (final PersistenceException e) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_CREATING_ERROR, e);
    }
  }

  public void delete(final Long payerId) {
    try {
      repository.deleteById(payerId);
    } catch (final PersistenceException e) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_DELETING_ERROR, e);
    }
  }

  public static VendorPayerEntity toEntity(final Long payerId, final VendorPayer vendorPayer) {
    return VendorPayerEntity.builder()
        .id(payerId)
        .payerName(vendorPayer.payerName())
        .vendorType(vendorPayer.vendorType())
        .vendorId(vendorPayer.vendorId())
        .notificationTypes(vendorPayer.notificationTypes())
        .applicationRegions(vendorPayer.applicationRegions())
        .vendorRegions(vendorPayer.vendorRegions())
        .build();
  }

  private static VendorPayerEntity toEntity(final VendorPayer vendorPayer) {
    return VendorPayerEntity.builder()
        .payerName(vendorPayer.payerName())
        .vendorType(vendorPayer.vendorType())
        .vendorId(vendorPayer.vendorId())
        .notificationTypes(vendorPayer.notificationTypes())
        .applicationRegions(vendorPayer.applicationRegions())
        .vendorRegions(vendorPayer.vendorRegions())
        .build();
  }

  public static VendorPayerDetailDto toDetailDto(final VendorPayerEntity entity) {
    return new VendorPayerDetailDto(
        entity.getId(),
        entity.getPayerName(),
        entity.getVendorType(),
        entity.getNotificationTypes(),
        entity.getVendorId(),
        entity.getApplicationRegions(),
        entity.getVendorRegions());
  }

  public static Boolean validateVendorAcceptable(
      final VendorPayer vendorPayer,
      final NotificationType notificationType,
      final ApplicationRegion applicationRegion,
      final VendorRegion vendorRegion) {
    if (vendorPayer == null) {
      return false;
    }
    return vendorPayer.notificationTypes().contains(notificationType) &&
        vendorPayer.applicationRegions().contains(applicationRegion) &&
        vendorPayer.vendorRegions().contains(vendorRegion);
  }
}
