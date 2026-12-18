package com.hmg.notification.base.domain.admin.billings;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.domain.admin.billings.model.dto.UnitPriceDetailDto;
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

@Builder
@Entity
@Table(name = "unit_prices")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EntityListeners(AuditingEntityListener.class)
@Data
public class UnitPriceEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "region")
  @Enumerated(EnumType.STRING)
  private ApplicationRegion region;

  @Column(name = "vendor")
  @Enumerated(EnumType.STRING)
  private VendorType vendor;

  @Column(name = "application_type")
  @Enumerated(EnumType.STRING)
  private ApplicationType applicationType;

  @Column(name = "billing_type")
  @Enumerated(EnumType.STRING)
  private BillingType billingType;

  @Column(name = "country_code")
  private String countryCode;

  @Column(name = "price")
  private Float price;

  @Column(name = "currency")
  private String currency;

  @Column(name = "applied_from")
  private ZonedDateTime appliedFrom;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_By")
  private String createdBy;

  @LastModifiedDate
  @Column(name = "updated_at")
  private ZonedDateTime updatedAt;

  @LastModifiedBy
  @Column(name = "updated_by")
  private String updatedBy;

  public UnitPriceDetailDto toDetailDto() {
    return new UnitPriceDetailDto(
        id,
        region,
        vendor,
        applicationType,
        billingType,
        countryCode,
        price,
        currency,
        appliedFrom
    );
  }
}
