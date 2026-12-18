package com.hmg.notification.base.domain.kakaotalk.record.model.entity;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordButtonDetailDto;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
@Table(name = "kakaotalk_record_buttons")
@EntityListeners({AuditingEntityListener.class})
@Data
public class KakaotalkRecordButtonEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "record_id", nullable = false)
  private Integer recordId;

  @Column(name = "ordering", nullable = false)
  private Integer ordering;

  @Column(name = "type", nullable = false)
  private String type;

  @Column(name = "name", nullable = false)
  private String name;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "link_mo")
  private String linkMo;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "link_pc")
  private String linkPc;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "scheme_ios")
  private String schemeIos;

  @Convert(converter = EncryptedColumnConverter.class)
  @Column(name = "scheme_android")
  private String schemeAndroid;

  @Column(name = "biz_form_id")
  private Integer bizFormId;

  @Column(name = "plugin_id")
  private String pluginId;

  @Column(name = "chat_extra")
  String chatExtra;

  @Column(name = "chat_event")
  String chatEvent;

  @Column(name = "relay_id")
  String relayId;

  @Column(name = "one_click_id")
  String oneClickId;

  @Column(name = "product_id")
  String productId;

  @Column(name = "target")
  String target;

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

  public static KakaotalkRecordButtonEntity of(
      Integer recordId,
      Integer ordering,
      String type,
      String name,
      String linkMo,
      String linkPc,
      String schemeIos,
      String schemeAndroid,
      Integer bizFormId,
      String pluginId) {
    return KakaotalkRecordButtonEntity.builder()
        .recordId(recordId)
        .ordering(ordering)
        .type(type)
        .name(name)
        .linkMo(linkMo)
        .linkPc(linkPc)
        .schemeIos(schemeIos)
        .schemeAndroid(schemeAndroid)
        .bizFormId(bizFormId)
        .pluginId(pluginId)
        .build();
  }

  public KakaotalkRecordButtonDetailDto toDetailDto() {
    return KakaotalkRecordButtonDetailDto.of(
        id,
        recordId,
        ordering,
        type,
        name,
        linkMo,
        linkPc,
        schemeIos,
        schemeAndroid,
        bizFormId,
        pluginId,
        chatExtra,
        chatEvent,
        relayId,
        oneClickId,
        productId,
        target);
  }
}
