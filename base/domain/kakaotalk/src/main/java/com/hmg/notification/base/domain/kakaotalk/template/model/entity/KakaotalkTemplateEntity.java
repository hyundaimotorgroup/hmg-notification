package com.hmg.notification.base.domain.kakaotalk.template.model.entity;

import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.domain.kakaotalk.sector.model.entity.KakaotalkResourceSectorEntity;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.stream.Streams;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "kakaotalk_templates")
@EntityListeners(AuditingEntityListener.class)
@Data
public class KakaotalkTemplateEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "product_id", nullable = false)
  private UUID productId;

  @Column(name = "application_id", nullable = false)
  private UUID applicationId;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "description")
  private String description;

  @Column(name = "template_code", nullable = false)
  private String templateCode;

  @Column(name = "channel_id", nullable = false)
  private String channelId;

  @Column(name = "content", nullable = false)
  private String content;

  @Column(name = "image_url")
  private String imageUrl;

  @Column(name = "message_type", nullable = false)
  private String messageType;

  @Column(name = "emphasize_type", nullable = false)
  private String emphasizeType;

  @Column(name = "security_flag", nullable = false)
  private Boolean securityFlag;

  @Column(name = "category_code", nullable = false)
  private String categoryCode;

  @JoinColumn(
      name = "template_id",
      referencedColumnName = "id",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToMany(fetch = FetchType.LAZY)
  @OrderBy("ordering ASC")
  private List<KakaotalkTemplateButtonEntity> buttons;

  @JoinColumn(
      name = "represent_link_id",
      referencedColumnName = "id",
      updatable = false,
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
  @OneToOne(fetch = FetchType.LAZY)
  private KakaotalkTemplateRepresentLinkEntity representLink;

  @Column(name = "registration_status", nullable = false)
  @Enumerated(EnumType.STRING)
  private TemplateRegistrationStatus registrationStatus;

  @Column(name = "enabled", nullable = false)
  private Boolean enabled;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false,
      updatable = false,
      name = "resource_id")
  @OneToMany(fetch = FetchType.EAGER, targetEntity = KakaotalkResourceSectorEntity.class)
  @SQLRestriction("application_type = 'KAKAOTALK' AND resource_type = 'TEMPLATE'")
  private List<KakaotalkResourceSectorEntity> sectors;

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

  public static KakaotalkTemplateEntity of(
      UUID applicationId,
      UUID productId,
      String name,
      String description,
      String templateCode,
      String channelId,
      String content,
      String imageUrl,
      String messageType,
      String emphasizeType,
      Boolean securityFlag,
      String categoryCode,
      TemplateRegistrationStatus registrationStatus,
      Boolean enabled) {
    return KakaotalkTemplateEntity.builder()
        .applicationId(applicationId)
        .productId(productId)
        .name(name)
        .description(description)
        .templateCode(templateCode)
        .channelId(channelId)
        .content(content)
        .imageUrl(imageUrl)
        .messageType(messageType)
        .emphasizeType(emphasizeType)
        .securityFlag(securityFlag)
        .categoryCode(categoryCode)
        .registrationStatus(registrationStatus)
        .enabled(enabled)
        .build();
  }

  public KakaotalkTemplateDetailDto toDetailDto() {
    return KakaotalkTemplateDetailDto.detailed(
        id,
        applicationId,
        productId,
        name,
        description,
        templateCode,
        channelId,
        content,
        imageUrl,
        messageType,
        emphasizeType,
        securityFlag,
        categoryCode,
        Streams.of(buttons)
            .map(KakaotalkTemplateButtonEntity::toDetailDto)
            .toList(),
        representLink == null ?
            null
            : representLink.toDetailDto(),
        registrationStatus,
        Streams.of(sectors).map(KakaotalkResourceSectorEntity::getName).collect(Collectors.toSet()),
        enabled,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy
    );
  }
}
