package com.hmg.notification.base.web.auth.config.filter;

import static com.hmg.notification.base.web.auth.utils.FilterResponseUtils.createUnauthorizedErrorResponse;

import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.config.FilterOrder;
import com.hmg.notification.base.common.dto.admin.HmgNotificationProperties;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ComponentType;
import com.hmg.notification.base.common.dto.admin.model.product.FullyQualifiedApiKeyResult;
import com.hmg.notification.base.common.dto.admin.service.AdminServiceInterface;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBoundForApi;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.annotation.Order;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

@Order(FilterOrder.API_KEY_CHECK_FILTER)
@Slf4j
public class ApiKeyCheckFilter extends OncePerRequestFilter {

  private final AdminServiceInterface adminService;
  private final List<String> includes;
  private final ApplicationRegion region;
  private final ComponentType componentType;
  private final AntPathMatcher antPathMatcher = new AntPathMatcher();

  private static final String ADMIN_PATH_PATTERN = "/api/v1/admin/**";

  public ApiKeyCheckFilter(
      AdminServiceInterface adminService,
      String webHost,
      ApplicationRegion region,
      HmgNotificationProperties hmgNotificationProperties,
      String... includes) {
    this.adminService = adminService;
    this.region = region;
    this.componentType = hmgNotificationProperties.componentType();
    this.includes = Arrays.asList(includes);
  }

  public static final String UNAUTHORIZED_ERROR_MESSAGE = /*language=json*/ """
  {
  "resultCode":401,
  "description":"API Key authorization failed. \
  Please check API Key and Product ID set successfully. \
  IF everything well, please also check region and notification method."
  }
  """;

  @Override
  public void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
      throws ServletException, IOException {
    try {
      final var apiKey = request.getHeader(HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER);
      final var productId = request.getHeader(HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER);
      final var sectorsRawString = request.getHeader(HeaderConstants.X_HMG_NOTIFICATION_SECTORS_HEADER);
      final var requestUrlPath = request.getServletPath();

      final var sectors = sectorsRawString == null ?
          PredefinedSector.PRIVILEGED_SECTORS :
          Set.of(sectorsRawString.split(","));

      String maskedApiKey = apiKey == null ? null : apiKey.substring(0, Math.min(8, apiKey.length())) + "****";
      log.debug(" 0 - ApiKey: {} ProductId: {} Sectors: {}", maskedApiKey, productId, sectors);

      if (StringUtils.isBlank(apiKey) || StringUtils.isBlank(productId)) {
        createUnauthorizedErrorResponse(response, UNAUTHORIZED_ERROR_MESSAGE);
        return;
      }

      final var apiKeyDetail = adminService.getApiKey(
          UUID.fromString(productId),
          UUID.fromString(apiKey));

      if (Objects.isNull(apiKeyDetail)) {
        log.debug("Failed to find ApiKeyDetail for productId: {} and apiKey: {}", productId, maskedApiKey);
        createUnauthorizedErrorResponse(response, UNAUTHORIZED_ERROR_MESSAGE);
        return;
      }

      if (!checkIfValidAccess(apiKeyDetail, requestUrlPath)) {
        log.debug("checkIfValidAccess failed for productId: {} apiKey: {} path: {}", productId, maskedApiKey, requestUrlPath);
        createUnauthorizedErrorResponse(response, UNAUTHORIZED_ERROR_MESSAGE);
        return;
      }

      request.setAttribute(
          "RequestBinding",
          RequestBoundForApi.builder()
              .region(region)
              .productId(apiKeyDetail.productId())
              .applicationId(apiKeyDetail.applicationId())
              .sectors(sectors)
              .isApi(true)
              .build());
      filterChain.doFilter(request, response);
    } catch (final RuntimeException e) {
      log.error("ApiKeyCheckFilter runtime exception", e);
      createUnauthorizedErrorResponse(response, UNAUTHORIZED_ERROR_MESSAGE);
    }
  }

  public boolean checkIfValidAccess(final FullyQualifiedApiKeyResult apiKeyDto, final String requestUriPath) {
    if (Objects.isNull(apiKeyDto)) {
      return false;
    }
    if (!componentType.getAllowedApplicationTypes().contains(apiKeyDto.applicationType())) {
      return false;
    }
    if (region != apiKeyDto.region()) {
      if (componentType == ComponentType.ADMIN) {
        return antPathMatcher.match(ADMIN_PATH_PATTERN, requestUriPath);
      }
      return false;
    }

    return true;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String requestUri = request.getServletPath();

    for (var include : includes) {
      if (antPathMatcher.match(include, requestUri)) {
        return false;
      }
    }
    return true;
  }
}
