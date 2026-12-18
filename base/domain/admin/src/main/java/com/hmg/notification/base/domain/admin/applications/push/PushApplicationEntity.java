package com.hmg.notification.base.domain.admin.applications.push;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.domain.admin.payer.VendorPayerEntity;
import com.hmg.notification.base.domain.admin.resource.sector.AdminResourceSectorEntity;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "push_applications")
@EntityListeners(AuditingEntityListener.class)
@Data
public class PushApplicationEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "enabled")
  private Boolean enabled;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "name")
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "region")
  private ApplicationRegion region;

  @Column(name = "application_region")
  @Enumerated(EnumType.STRING)
  private ApplicationRegion applicationRegion;

  @Column(name = "vendor_region")
  @Enumerated(EnumType.STRING)
  private VendorRegion vendorRegion;

  @Column(name = "apns_sandbox_principal")
  private String apnsSandboxPrincipal;

  @Column(name = "apns_sandbox_credential")
  private String apnsSandboxCredential;

  @Column(name = "apns_sandbox_aws_platform_application_arn")
  private String apnsSandboxAwsPlatformApplicationArn;

  @Column(name = "apns_principal")
  private String apnsPrincipal;

  @Column(name = "apns_credential")
  private String apnsCredential;

  @Column(name = "apns_aws_platform_application_arn")
  private String apnsAwsPlatformApplicationArn;

  @Column(name = "gcm_credential")
  private String gcmCredential;

  @Column(name = "gcm_aws_platform_application_arn")
  private String gcmAwsPlatformApplicationArn;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      name = "payer_id")
  @ManyToOne(fetch = FetchType.EAGER)
  private VendorPayerEntity vendorPayer;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false,
      updatable = false,
      name = "resource_id")
  @OneToMany(fetch = FetchType.EAGER, targetEntity = AdminResourceSectorEntity.class)
  @SQLRestriction("application_type = 'PUSH' AND resource_type = 'APPLICATION'")
  private List<AdminResourceSectorEntity> sectors;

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
}
