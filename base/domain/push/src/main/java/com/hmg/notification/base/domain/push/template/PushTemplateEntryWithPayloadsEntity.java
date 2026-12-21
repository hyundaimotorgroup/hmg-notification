package com.hmg.notification.base.domain.push.template;

import com.hmg.notification.base.domain.push.sector.PushResourceSectorEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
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
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "push_template_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
public class PushTemplateEntryWithPayloadsEntity {

  @Id
  @GeneratedValue
  @Column(name = "id")
  private UUID id;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false, updatable = false,
      name = "entry_id")
  @OneToMany(fetch = FetchType.EAGER, targetEntity = PushTemplatePayloadEntity.class)
  private List<PushTemplatePayloadEntity> payloads;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "name")
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "default_locale")
  private String defaultLocale;

  @Column(name = "is_basic_mode")
  private Boolean isBasicMode;

  @Column(name = "enabled")
  private Boolean enabled;

  @JoinColumn(
      referencedColumnName = "id",
      name = "entry_id",
      updatable = false)
  @OneToMany(
      fetch = FetchType.LAZY,
      targetEntity = PushTemplateTagEntity.class,
      cascade = {CascadeType.ALL})
  private Set<PushTemplateTagEntity> tags;

  @BatchSize(size = 100)
  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false,
      updatable = false,
      name = "resource_id")
  @OneToMany(fetch = FetchType.EAGER, targetEntity = PushResourceSectorEntity.class)
  @SQLRestriction("application_type = 'PUSH' AND resource_type = 'TEMPLATE'")
  private List<PushResourceSectorEntity> sectors;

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
}
