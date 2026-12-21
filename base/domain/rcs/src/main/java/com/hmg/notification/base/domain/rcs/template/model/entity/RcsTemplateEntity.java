package com.hmg.notification.base.domain.rcs.template.model.entity;

import com.hmg.notification.base.domain.rcs.sector.model.entity.RcsResourceSectorEntity;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "rcs_template_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
public class RcsTemplateEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "application_id", nullable = false)
  private UUID applicationId;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "label")
  private String label;

  @Column(name = "description")
  private String description;

  @Column(name = "enabled", nullable = false)
  private Boolean enabled;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false,
      updatable = false,
      name = "resource_id")
  @OneToMany(fetch = FetchType.EAGER, targetEntity = RcsResourceSectorEntity.class)
  @SQLRestriction("application_type = 'RCS' AND resource_type = 'TEMPLATE'")
  private List<RcsResourceSectorEntity> sectors;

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

  public static RcsTemplateEntity of(
      UUID productId,
      UUID applicationId,
      String name,
      String label,
      String description,
      Boolean enabled) {
    return RcsTemplateEntity.builder()
        .productId(productId)
        .applicationId(applicationId)
        .name(name)
        .label(label)
        .description(description)
        .enabled(enabled)
        .build();
  }
}
