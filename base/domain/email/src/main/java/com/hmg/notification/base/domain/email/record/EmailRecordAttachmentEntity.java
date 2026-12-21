package com.hmg.notification.base.domain.email.record;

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
@Table(name = "email_record_attachments")
@EntityListeners(AuditingEntityListener.class)
@Data
public class EmailRecordAttachmentEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Integer id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "application_id")
  private UUID applicationId;

  @Column(name = "record_entry_id")
  private UUID recordEntryId;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "payload_id")
  private Integer payloadId;

  @Column(name = "record_id")
  private Integer recordId;

  @Column(name = "filename")
  private String filename;

  @Column(name = "location")
  private String location;

  @Column(name = "size")
  private Long size;

  @Column(name = "content")
  private Boolean content;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;
}
