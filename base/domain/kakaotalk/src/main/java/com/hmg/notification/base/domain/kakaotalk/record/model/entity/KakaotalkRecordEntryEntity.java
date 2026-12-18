package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordEntryDetailDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "kakaotalk_record_entries")
@EntityListeners(AuditingEntityListener.class)
@Data
public class KakaotalkRecordEntryEntity {

  @Id
  @Column(name = "id")
  private UUID id;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "send_type")
  @Enumerated(EnumType.STRING)
  private SendType sendType;

  @Column(name = "published_at")
  private ZonedDateTime publishedAt;

  @Column(name = "published_by")
  private String publishedBy;

  @Column(name = "request_closed_at")
  private ZonedDateTime requestClosedAt;

  @Column(name = "submit_closed_at")
  private ZonedDateTime submitClosedAt;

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

  @PrePersist
  public void prePersist() {
    if (this.id == null) {
      this.id = UUID.randomUUID();
    }
  }

  public static KakaotalkRecordEntryEntity of(
      UUID applicationId,
      UUID productId,
      SendType sendType,
      ZonedDateTime publishedAt,
      String publishedBy) {
    return KakaotalkRecordEntryEntity.builder()
        .applicationId(applicationId)
        .sendType(sendType)
        .productId(productId)
        .publishedAt(publishedAt)
        .publishedBy(publishedBy)
        .build();
  }

  public static KakaotalkRecordEntryEntity of(
      UUID id,
      UUID applicationId,
      UUID productId,
      SendType sendType,
      ZonedDateTime publishedAt,
      String publishedBy,
      ZonedDateTime requestClosedAt,
      ZonedDateTime submitClosedAt) {
    return KakaotalkRecordEntryEntity.builder()
        .id(id)
        .applicationId(applicationId)
        .productId(productId)
        .sendType(sendType)
        .publishedAt(publishedAt)
        .publishedBy(publishedBy)
        .requestClosedAt(requestClosedAt)
        .submitClosedAt(submitClosedAt)
        .build();
  }

  public KakaotalkRecordEntryDetailDto toDetailDto() {
    return KakaotalkRecordEntryDetailDto.of(
        id,
        productId,
        applicationId,
        sendType,
        publishedAt,
        publishedBy,
        requestClosedAt,
        submitClosedAt);
  }
}
