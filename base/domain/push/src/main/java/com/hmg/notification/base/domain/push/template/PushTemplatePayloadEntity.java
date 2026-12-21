package com.hmg.notification.base.domain.push.template;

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
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "push_template_payloads")
@EntityListeners(AuditingEntityListener.class)
@Data
public class PushTemplatePayloadEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "entry_id")
  private UUID entryId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "locale")
  private String locale;

  @Column(name = "apns_payload")
  private String apnsPayload;

  @Column(name = "gcm_payload")
  private String gcmPayload;

  @Column(name = "default_payload")
  private String defaultPayload;

  @Column(name = "archived")
  private Boolean archived;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;
}
