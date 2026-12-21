package com.hmg.notification.base.domain.sms.setting.advertisement;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsOptOutType;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.SmsAdvertisementOptOutSettingDetailDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "sms_advertisement_opt_out_settings")
@EntityListeners(AuditingEntityListener.class)
@Data
public class SmsAdvertisementOptOutSettingEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "product_id")
  private UUID productId;

  @Column(name = "advertisement_setting_id")
  private Long advertisementSettingId;

  @Enumerated(EnumType.STRING)
  @Column(name = "type")
  private SmsOptOutType type;

  @Column(name = "number")
  private String number;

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

  static SmsAdvertisementOptOutSettingEntity of(
      @NonNull final UUID productId,
      @NotNull final Long advertisementSettingId,
      @NotNull final SmsOptOutType type,
      @NotNull final String number) {
    return builder().productId(productId)
        .advertisementSettingId(advertisementSettingId)
        .type(type)
        .number(number)
        .build();
  }

  public static SmsAdvertisementOptOutSettingDetailDto toDetailDto(
      @NonNull final SmsAdvertisementOptOutSettingEntity entity) {
    return SmsAdvertisementOptOutSettingDetailDto.builder()
        .advertisementOptOutSettingId(entity.id)
        .productId(entity.productId)
        .advertisementSettingId(entity.advertisementSettingId)
        .type(entity.type)
        .number(entity.number)
        .createdAt(entity.createdAt)
        .createdBy(entity.createdBy)
        .updatedAt(entity.updatedAt)
        .updatedBy(entity.updatedBy)
        .build();
  }

  public static List<SmsAdvertisementOptOutSettingDetailDto> toDetailDtos(List<SmsAdvertisementOptOutSettingEntity> entities) {
    return Streams.of(entities).map(SmsAdvertisementOptOutSettingEntity::toDetailDto).toList();
  }
}
