package com.hmg.notification.backends.admin.model.dto;

import com.hmg.notification.backends.admin.model.application.kakaotalk.UpdateKakaotalkApplicationChannelMetaDto;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.RegisterKakaotalkApplication;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.model.dto.CreateApplicationDto;
import java.util.Set;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RegisterKakaotalkApplicationMock(
    UUID productId,
    VendorPayerResult vendorPayer,
    String name,
    ApplicationRegion applicationRegion,
    VendorRegion vendorRegion,
    PhaseType phase,
    String description,
    String channelId,
    String adminPhoneNumber,
    String categoryCode,
    Set<String> sectors) implements RegisterKakaotalkApplication {

  public CreateApplicationDto toCreateApplication() {
    return CreateApplicationDto.builder()
        .name(this.name())
        .applicationRegion(this.applicationRegion())
        .vendorRegion(this.vendorRegion())
        .description(this.description())
        .productId(this.productId())
        .vendorPayer(this.vendorPayer())
        .build();
  }

  public UpdateKakaotalkApplicationChannelMetaDto toUpdateChannel(final UUID applicationId) {
    return UpdateKakaotalkApplicationChannelMetaDto.builder()
        .applicationId(applicationId)
        .channelId(this.channelId())
        .adminPhoneNumber(this.adminPhoneNumber())
        .categoryCode(this.categoryCode())
        .build();
  }

}
