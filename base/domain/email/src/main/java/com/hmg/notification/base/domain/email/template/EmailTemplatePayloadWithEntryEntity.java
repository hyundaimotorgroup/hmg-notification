package com.hmg.notification.base.domain.email.template;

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
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "email_template_payloads")
@EntityListeners(AuditingEntityListener.class)
@Data
class EmailTemplatePayloadWithEntryEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false,
      updatable = false,
      name = "entry_id")
  @ManyToOne(fetch = FetchType.EAGER, targetEntity = EmailTemplateEntryEntity.class)
  private EmailTemplateEntryEntity entry;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "locale")
  private String locale;

  @Column(name = "subject")
  private String subject;

  @Column(name = "delivery_type")
  private String deliveryType;

  @Column(name = "text")
  private String text;

  @Column(name = "html")
  private String html;

  @Column(name = "archived")
  private Boolean archived;

  @JoinColumn(
      name = "payload_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToMany(fetch = FetchType.EAGER)
  private List<EmailPayloadAttachmentEntity> attachments;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;
}
