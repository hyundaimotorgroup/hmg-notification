package com.hmg.notification.base.domain.sms.template;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementOptOutSettingEntity;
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
import jakarta.persistence.OneToOne;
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
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "sms_template_payloads")
@EntityListeners(AuditingEntityListener.class)
@Data
public class SmsTemplatePayloadWithEntryEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "entry_id")
  private UUID entryId;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "title")
  private String title;

  @Column(name = "body")
  private String body;

  @Column(name = "archived")
  private Boolean archived;

  @Column(name = "type")
  private String type;

  @JoinColumn(
      name = "payload_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToMany(fetch = FetchType.EAGER)
  @SQLRestriction("deleted = FALSE")
  private List<SmsPayloadAttachmentEntity> attachments;

  @JoinColumn(
      name = "entry_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @ManyToOne(fetch = FetchType.EAGER)
  private SmsTemplateEntryEntity entry;

  @Column(name = "delivery_type")
  @Enumerated(EnumType.STRING)
  private SmsDeliveryType deliveryType;

  @JoinColumn(
      name = "advertisement_opt_out_setting_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToOne(fetch = FetchType.LAZY, targetEntity = SmsAdvertisementOptOutSettingEntity.class)
  private SmsAdvertisementOptOutSettingEntity optOutSetting;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;
}
