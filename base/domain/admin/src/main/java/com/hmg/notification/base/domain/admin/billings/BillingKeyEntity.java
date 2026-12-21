package com.hmg.notification.base.domain.admin.billings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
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
import lombok.NonNull;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder
@Entity
@Table(name = "billing_keys")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@EntityListeners(AuditingEntityListener.class)
@Data
public class BillingKeyEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "billing_key")
  private String billingKey;

  @Column(name = "description")
  private String description;

  @Column(name = "deleted")
  private Boolean deleted;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

  @Column(name = "deleted_at")
  private ZonedDateTime deletedAt;

  @Column(name = "deleted_by")
  private String deletedBy;

  public void softDelete(@NonNull String deletedBy) {
    this.deleted = true;
    this.deletedAt = ZonedDateTime.now();
    this.deletedBy = deletedBy;
  }

  public String getCspBillingKey() {
    if (this.billingKey == null) {
      return this.productId.toString();
    }
    return this.productId + ":" + this.billingKey;
  }
}
