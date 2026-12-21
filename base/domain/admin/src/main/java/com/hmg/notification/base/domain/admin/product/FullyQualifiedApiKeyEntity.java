package com.hmg.notification.base.domain.admin.product;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.domain.admin.applications.email.EmailApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.KakaotalkApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.push.PushApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.sms.SmsApplicationEntity;
import com.hmg.notification.base.domain.admin.applications.whatsapp.model.entity.WhatsAppApplicationEntity;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "api_keys")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EntityListeners(AuditingEntityListener.class)
@Data
public class FullyQualifiedApiKeyEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "enabled")
  private Boolean enabled;

  @Column(name = "application_region")
  private ApplicationRegion applicationRegion;

  @Column(name = "application_type")
  private String applicationType;

  @JoinColumn(name = "application_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), insertable = false, updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private EmailApplicationEntity emailApplication;

  @JoinColumn(name = "application_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), insertable = false, updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private SmsApplicationEntity smsApplication;

  @JoinColumn(name = "application_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), insertable = false, updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private PushApplicationEntity pushApplication;

  @JoinColumn(name = "application_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), insertable = false, updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private KakaotalkApplicationEntity kakaotalkApplication;

  @JoinColumn(name = "application_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), insertable = false, updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private WhatsAppApplicationEntity whatsAppApplication;

  @JoinColumn(name = "application_id", referencedColumnName = "id", foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT), insertable = false, updatable = false)
  @ManyToOne(fetch = FetchType.LAZY)
  private RcsApplicationEntity rcsApplication;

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
