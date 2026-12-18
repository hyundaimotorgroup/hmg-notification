package com.hmg.notification.base.domain.kakaotalk.sector.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.domain.kakaotalk.sector.model.dto.ResourceSectorDetailDto;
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
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "resource_sectors")
@EntityListeners(AuditingEntityListener.class)
@Data
public class KakaotalkResourceSectorEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "sector")
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(name = "application_type")
  private ApplicationType applicationType;

  @Enumerated(EnumType.STRING)
  @Column(name = "resource_type")
  private SectoredResourceType resourceType;

  @Column(name = "resource_id")
  private UUID resourceId;

  @Column(name = "deleted")
  private Boolean deleted;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

  @LastModifiedDate
  @Column(name = "updated_at")
  private ZonedDateTime updatedAt;

  @LastModifiedBy
  @Column(name = "updated_by")
  private String updatedBy;


  static KakaotalkResourceSectorEntity of(
      @NonNull final String name,
      @NonNull final SectoredResource resource) {
    return KakaotalkResourceSectorEntity.builder()
        .productId(resource.productId())
        .name(name)
        .applicationType(resource.applicationType())
        .resourceType(resource.resourceType())
        .resourceId(resource.resourceId())
        .deleted(false)
        .build();
  }

  static List<KakaotalkResourceSectorEntity> of(
      @NonNull final Set<String> names,
      @NonNull final SectoredResource resource) {
    return Streams.of(names)
        .map(name -> of(name, resource))
        .toList();
  }

  static ResourceSectorDetailDto toDetailDto(
      @NonNull final KakaotalkResourceSectorEntity entity) {
    return ResourceSectorDetailDto.builder()
        .productId(entity.productId)
        .name(entity.name)
        .applicationType(entity.applicationType)
        .resourceType(entity.resourceType)
        .resourceId(entity.resourceId)
        .build();
  }

  static List<ResourceSectorDetailDto> toDetailDtos(List<KakaotalkResourceSectorEntity> entities) {
    return Streams.of(entities)
        .map(KakaotalkResourceSectorEntity::toDetailDto)
        .toList();
  }
}
