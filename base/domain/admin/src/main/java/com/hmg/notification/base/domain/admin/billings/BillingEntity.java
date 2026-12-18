package com.hmg.notification.base.domain.admin.billings;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.BillingType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.domain.admin.billings.model.dto.BillingHistoryDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductEntity;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder
@Entity
@Table(name = "billings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EntityListeners(AuditingEntityListener.class)
@Data
public class BillingEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "application_id")
  private UUID applicationId;

  @JoinColumn(
      name = "product_id",
      referencedColumnName = "id",
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @ManyToOne(fetch = FetchType.LAZY)
  private ProductEntity product;

  @Column(name = "billing_key")
  private String billingKey;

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

  @Column(name = "counter_unit")
  private String counterUnit;

  @Column(name = "counter")
  private Float counter;

  @Column(name = "price")
  private Float price;

  @Column(name = "currency")
  private String currency;

  @Column(name = "billing_year")
  private Integer billingYear;

  @Column(name = "billing_month")
  private Integer billingMonth;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private ZonedDateTime updatedAt;

  public BillingHistoryDetailDto toDetailDto() {
    return new BillingHistoryDetailDto(
        id,
        product.getId(),
        product.getName(),
        applicationId,
        billingKey,
        region,
        vendor,
        applicationType,
        billingType,
        countryCode,
        counterUnit,
        counter.toString(),
        price.toString(),
        currency,
        createdAt,
        updatedAt
    );
  }
}
