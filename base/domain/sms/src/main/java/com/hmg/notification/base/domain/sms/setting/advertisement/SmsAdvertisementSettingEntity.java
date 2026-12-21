package com.hmg.notification.base.domain.sms.setting.advertisement;

import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.AdvertisementSettingDetailDto;
import jakarta.persistence.Column;
import jakarta.persistence.ConstraintMode;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Entity
@Table(name = "sms_advertisement_settings")
@EntityListeners(AuditingEntityListener.class)
@Data
class SmsAdvertisementSettingEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "country_code")
  private String countryCode;

  @Column(name = "send_advertisement")
  private Boolean sendAdvertisement;

  @Column(name = "send_after_night")
  private Boolean sendAfterNight;

  @JoinColumn(referencedColumnName = "id",
      foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT),
      insertable = false,
      updatable = false,
      name = "advertisement_setting_id")
  @OneToMany(targetEntity = SmsAdvertisementOptOutSettingEntity.class)
  private List<SmsAdvertisementOptOutSettingEntity> optOutSettings;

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


  static SmsAdvertisementSettingEntity of(
      @NonNull final UUID productId,
      @NotNull final String countryCode) {
    return builder()
        .productId(productId)
        .countryCode(countryCode)
        .build();
  }

  static AdvertisementSettingDetailDto toDetailDto(
      @NonNull final SmsAdvertisementSettingEntity entity) {
    return AdvertisementSettingDetailDto.builder()
        .advertisementSettingId(entity.id)
        .productId(entity.productId)
        .countryCode(entity.countryCode)
        .sendAdvertisement(entity.sendAdvertisement)
        .sendAfterNight(entity.sendAfterNight)
        .countryCode(entity.countryCode)
        .optOutSettings(SmsAdvertisementOptOutSettingEntity.toDetailDtos(entity.optOutSettings))
        .createdAt(entity.createdAt)
        .createdBy(entity.createdBy)
        .updatedAt(entity.updatedAt)
        .updatedBy(entity.updatedBy)
        .build();
  }

  static List<AdvertisementSettingDetailDto> toDetailDtos(List<SmsAdvertisementSettingEntity> entities) {
    return Streams.of(entities)
        .map(SmsAdvertisementSettingEntity::toDetailDto)
        .toList();
  }
}
