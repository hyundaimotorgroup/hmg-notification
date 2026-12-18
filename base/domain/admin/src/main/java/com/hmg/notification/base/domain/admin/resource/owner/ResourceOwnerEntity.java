package com.hmg.notification.base.domain.admin.resource.owner;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.ResourceOwner;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import com.hmg.notification.base.domain.admin.resource.owner.model.dto.ResourceOwnerDetailDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "resource_owners")
@EntityListeners(AuditingEntityListener.class)
@Data
class ResourceOwnerEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "resource")
  private String resource;

  @Column(name = "reference_id")
  private String referenceId;

  @Column(name = "region")
  @Enumerated(EnumType.STRING)
  private ApplicationRegion region;

  @Column(name = "vendor")
  @Enumerated(EnumType.STRING)
  private VendorType vendor;

  @Column(name = "payer")
  private String payer;

  @Column(name = "resource_type")
  @Enumerated(EnumType.STRING)
  private ResourceType resourceType;

  @Column(name = "owner_product_id")
  private UUID ownerProductId;

  @Column(name = "is_registered_by_notification")
  private Boolean isRegisteredByNotification;

  @Column(name = "registered_at")
  private ZonedDateTime registeredAt;

  @Column(name = "created_at")
  @CreatedDate
  private ZonedDateTime createdAt;

  @Column(name = "created_by")
  @CreatedBy
  private String createdBy;

  @Column(name = "updated_at")
  @LastModifiedDate
  private ZonedDateTime updatedAt;

  @Column(name = "updated_by")
  @LastModifiedBy
  private String updatedBy;

  public static ResourceOwnerEntity of(final ResourceOwner dto) {
    final var ResourceOwnerEntity = new ResourceOwnerEntity();
    BeanUtils.copyProperties(dto, ResourceOwnerEntity);
    return ResourceOwnerEntity;
  }

  public ResourceOwnerDetailDto toDetailDto() {
    return new ResourceOwnerDetailDto(
        id,
        resource,
        referenceId,
        region,
        vendor,
        payer,
        resourceType,
        ownerProductId,
        isRegisteredByNotification,
        registeredAt,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy
    );
  }
}
