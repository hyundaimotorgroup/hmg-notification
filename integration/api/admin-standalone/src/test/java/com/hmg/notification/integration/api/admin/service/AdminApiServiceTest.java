package com.hmg.notification.integration.api.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.admin.model.application.email.RegisterEmailApplicationDto;
import com.hmg.notification.backends.admin.model.application.email.UpdateEmailApplicationFromDto;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

class AdminApiServiceTest {

  private final AdminService adminService;
  private final AdminApiService adminApiService;

  private static final VendorPayerDetailDto VENDOR_PAYER = new VendorPayerDetailDto(
      0L,
      "AWS ICT Payer",
      VendorType.AWS,
      List.of(NotificationType.EMAIL, NotificationType.PUSH, NotificationType.SMS),
      "12345",
      List.of(ApplicationRegion.KR, ApplicationRegion.EU, ApplicationRegion.NA),
      List.of(VendorRegion.KR));

  public AdminApiServiceTest() {
    this.adminService = mock(AdminService.class);

    this.adminApiService = new AdminApiService(adminService);
  }

  @DisplayName("Register Email application with domain true; success")
  @ParameterizedTest
  @ValueSource(strings = {"sun.cold@example.com", "@example.com", "example.com"})
  void registerEmailApplicationWithDomain(String fromEmail) {
    // given
    final var productId = UUID.randomUUID().toString();
    final var region = ApplicationRegion.KR.toString();
    final var vendorRegion = VendorRegion.KR.toString();
    final var name = "application name";
    final var description = "application description";
    final var fromName = "system";
    final var isDomainOnly = true;
    final var sectors = PredefinedSector.PRIVILEGED_SECTORS;

    var application = EmailApplicationDetailDto.builder()
        .productId(UUID.fromString(productId))
        .applicationId(UUID.randomUUID())
        .name(name)
        .description(description)
        .enabled(true)
        .fromArn("arn")
        .fromEmail("example.com")
        .fromName(fromName)
        .sectors(sectors)
        .vendorPayer(VENDOR_PAYER)
        .isDomainOnly(true)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(adminService.getVendorPayerById(0L)).thenReturn(VENDOR_PAYER);
    when(adminService.validateVendorAcceptable(any(), any(), any(), any())).thenReturn(true);
    when(adminService.checkAndInitializeSesArn(any(), any(), any())).thenReturn("arn");
    when(adminService.registerEmailApplication(any())).thenReturn(application);

    // when
    var actual = adminApiService.registerEmailApplication(productId, 0L, region, vendorRegion, name, description,
        fromEmail, fromName, isDomainOnly, sectors);

    // then
    var captor = ArgumentCaptor.forClass(RegisterEmailApplicationDto.class);
    verify(adminService).registerEmailApplication(captor.capture());

    var captureData = captor.getValue();
    assertThat(captureData.fromEmail()).isEqualTo("example.com");
    assertThat(captureData.isDomainOnly()).isTrue();
  }

  @DisplayName("Register Email application with domain false; success")
  @ParameterizedTest
  @ValueSource(strings = {"sun.cold@example.com", "@example.com", "example.com"})
  void registerEmailApplicationWithDomainFalse(String fromEmail) {
    // give
    final var productId = UUID.randomUUID().toString();
    final var region = ApplicationRegion.KR;
    final var vendorRegion = VendorRegion.KR;
    final var name = "application name";
    final var description = "application description";
    final var fromName = "system";
    final var isDomainOnly = false;
    final var sectors = PredefinedSector.PRIVILEGED_SECTORS;

    var application = EmailApplicationDetailDto.builder()
        .productId(UUID.fromString(productId))
        .applicationId(UUID.randomUUID())
        .applicationRegion(region)
        .vendorRegion(vendorRegion)
        .name(name)
        .description(description)
        .enabled(true)
        .fromArn("arn")
        .fromEmail(fromEmail)
        .fromName(fromName)
        .sectors(sectors)
        .vendorPayer(VENDOR_PAYER)
        .isDomainOnly(isDomainOnly)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(adminService.getVendorPayerById(0L)).thenReturn(VENDOR_PAYER);
    when(adminService.validateVendorAcceptable(any(), any(), any(), any())).thenReturn(true);
    when(adminService.checkAndInitializeSesArn(any(), any(), any())).thenReturn("arn");
    when(adminService.registerEmailApplication(any())).thenReturn(application);

    // when
    var actual = adminApiService.registerEmailApplication(productId, 0L, region.toString(), vendorRegion.toString(), name, description,
        fromEmail, fromName, isDomainOnly, sectors);

    // then
    var captor = ArgumentCaptor.forClass(RegisterEmailApplicationDto.class);
    verify(adminService).registerEmailApplication(captor.capture());

    var captureData = captor.getValue();
    assertThat(captureData.fromEmail()).isEqualTo(fromEmail);
    assertThat(captureData.isDomainOnly()).isFalse();
  }

  @DisplayName("Update Email application with domain true; success")
  @ParameterizedTest
  @ValueSource(strings = {"sun.cold@example.com", "@example.com", "example.com"})
  void updateEmailApplicationWithDomain(String fromEmail) {
    // give
    final var productId = UUID.randomUUID().toString();
    final var applicationId = UUID.randomUUID();
    final var region = ApplicationRegion.KR;
    final var vendorRegion = VendorRegion.KR;
    final var name = "application name";
    final var description = "application description";
    final var fromName = "system";
    final var isDomainOnly = true;
    final var sectors = PredefinedSector.PRIVILEGED_SECTORS;

    var application = EmailApplicationDetailDto.builder()
        .productId(UUID.fromString(productId))
        .applicationId(applicationId)
        .name(name)
        .description(description)
        .enabled(true)
        .fromArn("arn")
        .fromEmail("example.com")
        .fromName(fromName)
        .sectors(sectors)
        .applicationRegion(region)
        .vendorRegion(vendorRegion)
        .vendorPayer(VENDOR_PAYER)
        .isDomainOnly(isDomainOnly)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(adminService.getEmailApplication(applicationId)).thenReturn(application);
    when(adminService.updateEmailApplicationFrom(any())).thenReturn(application);

    // when
    var actual = adminApiService.updateEmailApplicationFrom(applicationId, fromEmail, fromName, isDomainOnly);

    // then
    var captor = ArgumentCaptor.forClass(UpdateEmailApplicationFromDto.class);
    verify(adminService).updateEmailApplicationFrom(captor.capture());

    var captureData = captor.getValue();
    assertThat(captureData.fromEmail()).isEqualTo("example.com");
    assertThat(captureData.isDomainOnly()).isTrue();
  }

  @DisplayName("Update Email application with domain false; success")
  @ParameterizedTest
  @ValueSource(strings = {"sun.cold@example.com", "@example.com", "example.com"})
  void updateEmailApplicationWithDomainFalse(String fromEmail) {
    // give
    final var productId = UUID.randomUUID().toString();
    final var applicationId = UUID.randomUUID();
    final var region = ApplicationRegion.KR;
    final var vendorRegion = VendorRegion.KR;
    final var name = "application name";
    final var description = "application description";
    final var fromName = "system";
    final var isDomainOnly = false;
    final var sectors = PredefinedSector.PRIVILEGED_SECTORS;

    var application = EmailApplicationDetailDto.builder()
        .productId(UUID.fromString(productId))
        .applicationId(applicationId)
        .name(name)
        .applicationRegion(region)
        .vendorRegion(vendorRegion)
        .description(description)
        .enabled(true)
        .fromArn("arn")
        .fromEmail("example.com")
        .fromName(fromName)
        .sectors(sectors)
        .vendorPayer(VENDOR_PAYER)
        .isDomainOnly(isDomainOnly)
        .createdAt(ZonedDateTime.now())
        .createdBy("UNKNOWN")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("UNKNOWN")
        .build();
    when(adminService.getEmailApplication(applicationId)).thenReturn(application);
    when(adminService.updateEmailApplicationFrom(any())).thenReturn(application);

    // when
    var actual = adminApiService.updateEmailApplicationFrom(applicationId, fromEmail, fromName, isDomainOnly);

    // then
    var captor = ArgumentCaptor.forClass(UpdateEmailApplicationFromDto.class);
    verify(adminService).updateEmailApplicationFrom(captor.capture());

    var captureData = captor.getValue();
    assertThat(captureData.fromEmail()).isEqualTo(fromEmail);
    assertThat(captureData.isDomainOnly()).isFalse();
  }
}