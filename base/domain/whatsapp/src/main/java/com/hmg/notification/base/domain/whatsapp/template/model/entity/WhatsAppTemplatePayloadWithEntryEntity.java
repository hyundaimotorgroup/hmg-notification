package com.hmg.notification.base.domain.whatsapp.template.model.entity;

import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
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

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "whatsapp_template_payloads")
@EntityListeners(AuditingEntityListener.class)
@Data
public class WhatsAppTemplatePayloadWithEntryEntity {

  @EmbeddedId
  private WhatsAppTemplatePayloadEntity.TemplateUniqueKey uniqueKey;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "sender")
  private String sender;

  @Column(name = "name")
  private String name;

  @Column(name = "category")
  @Enumerated(EnumType.STRING)
  private WhatsAppTemplateCategory category;

  @Column(name = "label")
  private String label;

  @Column(name = "description")
  private String description;

  @Column(name = "vendor_template_id")
  private String vendorTemplateId;

  @Column(name = "business_account_id")
  private Long businessAccountId;

  @Column(name = "status")
  private String status;

  @Column(name = "status_reason")
  private String statusReason;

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

  @JoinColumn(
      name = "id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @ManyToOne(fetch = FetchType.EAGER)
  private WhatsAppTemplateEntryEntity entry;

  @Embeddable
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class TemplateUniqueKey implements Serializable {

    @Column(name = "id")
    private UUID id;

    @Column(name = "language")
    private String language;
  }
}
