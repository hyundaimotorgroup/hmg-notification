package com.hmg.notification.base.domain.rcs.template.model.entity;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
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

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "rcs_template_payloads")
@EntityListeners(AuditingEntityListener.class)
@Data
public class RcsTemplatePayloadEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "entry_id", nullable = false)
  private UUID entryId;

  @Enumerated(EnumType.STRING)
  @Column(name = "content_type", nullable = false)
  private RcsContentType contentType;

  @Column(name = "content_json", nullable = false)
  private String contentJson;

  @Column(name = "archived", nullable = false)
  private Boolean archived;

  @JoinColumn(
      name = "entry_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @ManyToOne(fetch = FetchType.LAZY)
  private RcsTemplateEntity entry;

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

  public static RcsTemplatePayloadEntity of(
      UUID entryId,
      String contentJson,
      RcsContentType contentType) {
    return RcsTemplatePayloadEntity.builder()
        .entryId(entryId)
        .contentJson(contentJson)
        .contentType(contentType)
        .archived(false)
        .build();
  }
}