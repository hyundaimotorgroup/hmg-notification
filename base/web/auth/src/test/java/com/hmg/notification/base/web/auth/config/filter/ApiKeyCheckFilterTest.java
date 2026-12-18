package com.hmg.notification.base.web.auth.config.filter;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.hmg.notification.base.common.dto.admin.HmgNotificationProperties;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.ComponentType;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.model.product.FullyQualifiedApiKeyResult;
import com.hmg.notification.base.common.dto.admin.service.AdminServiceInterface;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.config.filter.ApiKeyCheckFilter;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class ApiKeyCheckFilterTest {

  private final ApiKeyCheckFilter adminKrApiKeyCheckFilter;
  private final ApiKeyCheckFilter emailNaApiKeyCheckFilter;

  private final AdminServiceInterface adminService;

  public ApiKeyCheckFilterTest() {

    adminService = mock(AdminServiceInterface.class);

    adminKrApiKeyCheckFilter = new ApiKeyCheckFilter(
        adminService,
        "",
        ApplicationRegion.KR,
        new HmgNotificationProperties(PhaseType.DEV, ComponentType.ADMIN),
        "");
    emailNaApiKeyCheckFilter = new ApiKeyCheckFilter(
        adminService,
        "",
        ApplicationRegion.NA,
        new HmgNotificationProperties(PhaseType.DEV, ComponentType.EMAIL),
        "");
  }

  @Test
  public void doFilterInternalTest_Success_PassEmailKrForAdminKr() throws ServletException, IOException {
    // given
    final var apiKey = UUID.fromString("0fab68b9-8afe-4376-baa6-2f574b2f0d6c");
    final var applicationId = UUID.fromString("bc3151e5-a36a-492f-9283-a16e594bac7a");
    final var productId = UUID.fromString("5bf747a3-41d9-4add-92ec-aad973580664");
    final var fullyQualifiedApiKey = new FullyQualifiedApiKeyDto(
        productId,
        applicationId,
        apiKey,
        ApplicationRegion.KR,
        ApplicationType.EMAIL,
        true,
        ZonedDateTime.now(),
        "UNKNOWN");
    final var sector = "ALL";
    final var request = new MockHttpServletRequest();
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER, apiKey);
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, productId);
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER, sector);
    final var response = mock(MockHttpServletResponse.class);
    final var filterChain = mock(MockFilterChain.class);
    when(adminService.getApiKey(eq(productId), eq(apiKey)))
        .thenReturn(fullyQualifiedApiKey);

    // when
    adminKrApiKeyCheckFilter.doFilterInternal(request, response, filterChain);

    // then
    Mockito.verify(filterChain, times(1)).doFilter(any(), any());
    Mockito.verify(response, times(0)).setStatus(anyInt());
  }

  @Test
  public void doFilterInternalTest_Success_PassEmailNaForAdminKr() throws ServletException, IOException {
    // given: cross-region (NA key) calling an ADMIN-KR endpoint at an admin path is permitted
    final var apiKey = UUID.fromString("0fab68b9-8afe-4376-baa6-2f574b2f0d6c");
    final var applicationId = UUID.fromString("bc3151e5-a36a-492f-9283-a16e594bac7a");
    final var productId = UUID.fromString("5bf747a3-41d9-4add-92ec-aad973580664");
    final var fullyQualifiedApiKey = new FullyQualifiedApiKeyDto(
        productId,
        applicationId,
        apiKey,
        ApplicationRegion.NA,
        ApplicationType.EMAIL,
        true,
        ZonedDateTime.now(),
        "UNKNOWN");
    final var sector = "ALL";
    final var request = new MockHttpServletRequest();
    request.setServletPath("/api/v1/admin/products");
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER, apiKey);
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, productId);
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER, sector);
    final var response = mock(MockHttpServletResponse.class);
    final var filterChain = mock(MockFilterChain.class);
    when(adminService.getApiKey(eq(productId), eq(apiKey)))
        .thenReturn(fullyQualifiedApiKey);

    // when
    adminKrApiKeyCheckFilter.doFilterInternal(request, response, filterChain);

    // then
    Mockito.verify(filterChain, times(1)).doFilter(any(), any());
    Mockito.verify(response, times(0)).setStatus(anyInt());
  }

  @Test
  public void doFilterInternalTest_Success_PassEmailNaForEmailNa() throws ServletException, IOException {
    // given
    final var apiKey = UUID.fromString("0fab68b9-8afe-4376-baa6-2f574b2f0d6c");
    final var applicationId = UUID.fromString("bc3151e5-a36a-492f-9283-a16e594bac7a");
    final var productId = UUID.fromString("5bf747a3-41d9-4add-92ec-aad973580664");
    final var fullyQualifiedApiKey = new FullyQualifiedApiKeyDto(
        productId,
        applicationId,
        apiKey,
        ApplicationRegion.NA,
        ApplicationType.EMAIL,
        true,
        ZonedDateTime.now(),
        "UNKNOWN");
    final var sector = "ALL";
    final var request = new MockHttpServletRequest();
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER, apiKey);
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, productId);
    request.addHeader(HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER, sector);
    final var response = mock(MockHttpServletResponse.class);
    final var filterChain = mock(MockFilterChain.class);
    when(adminService.getApiKey(eq(productId), eq(apiKey)))
        .thenReturn(fullyQualifiedApiKey);

    // when
    emailNaApiKeyCheckFilter.doFilterInternal(request, response, filterChain);

    // then
    Mockito.verify(filterChain, times(1)).doFilter(any(), any());
    Mockito.verify(response, times(0)).setStatus(anyInt());
  }

  private record FullyQualifiedApiKeyDto(
      UUID productId,
      UUID applicationId,
      UUID apiKey,
      ApplicationRegion region,
      ApplicationType applicationType,
      Boolean enabled,
      ZonedDateTime createdAt,
      String createdBy
  ) implements FullyQualifiedApiKeyResult {
  }
}
