package com.hmg.notification.base.domain.push.template;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode.Exclude;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "push_template_tags")
@EntityListeners(AuditingEntityListener.class)
@Data
@ToString(exclude = "entry")
class PushTemplateTagEntity {

  @EmbeddedId
  private Key id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "entry_id", insertable = false, updatable = false)
  @MapsId("entryId")
  @Exclude
  private PushTemplateEntryEntity entry;

  @CreatedDate
  @Column(name = "created_at")
  private ZonedDateTime createdAt;

  @CreatedBy
  @Column(name = "created_by")
  private String createdBy;

  @Embeddable
  @NoArgsConstructor(access = AccessLevel.PROTECTED)
  @AllArgsConstructor(access = AccessLevel.PRIVATE)
  @Builder(access = AccessLevel.PROTECTED)
  @Data
  static class Key implements Serializable {

    @Column(name = "application_id")
    private UUID applicationId;

    @Column(name = "entry_id", insertable = false, updatable = false)
    private UUID entryId;

    @Column(name = "name")
    private String name;
  }
}
