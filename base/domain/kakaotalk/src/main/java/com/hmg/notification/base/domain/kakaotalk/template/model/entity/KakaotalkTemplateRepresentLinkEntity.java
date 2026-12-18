package com.hmg.notification.base.domain.kakaotalk.template.model.entity;

import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateRepresentLinkDetailDto;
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
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "kakaotalk_template_represent_links")
@EntityListeners(AuditingEntityListener.class)
@Data
public class KakaotalkTemplateRepresentLinkEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "link_mo")
  private String linkMo;

  @Column(name = "link_pc")
  private String linkPc;

  @Column(name = "scheme_ios")
  private String schemeIos;

  @Column(name = "scheme_android")
  private String schemeAndroid;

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

  public static KakaotalkTemplateRepresentLinkEntity of(
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid) {
    return KakaotalkTemplateRepresentLinkEntity.builder()
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .build();
  }

  public KakaotalkTemplateRepresentLinkDetailDto toDetailDto() {
    return KakaotalkTemplateRepresentLinkDetailDto.of(
        id,
        linkMo,
        linkPc,
        schemeIos,
        schemeAndroid,
        createdAt,
        createdBy,
        updatedAt,
        updatedBy
    );
  }
}
