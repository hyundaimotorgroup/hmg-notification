package com.hmg.notification.integration.api.admin.service;

import static com.hmg.notification.integration.api.admin.service.CommunicationUtils.fromRequest;
import static com.hmg.notification.integration.api.admin.service.CommunicationUtils.toResponse;
import static com.hmg.notification.integration.api.admin.service.CommunicationUtils.toVendorPayersResponse;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.admin.model.application.email.RegisterEmailApplicationDto;
import com.hmg.notification.backends.admin.model.application.email.UpdateEmailApplicationFromDto;
import com.hmg.notification.backends.admin.model.application.kakaotalk.RegisterKakaotalkApplicationDto;
import com.hmg.notification.backends.admin.model.application.kakaotalk.UpdateKakaotalkApplicationChannelMetaDto;
import com.hmg.notification.backends.admin.model.application.push.RegisterPushApplicationDto;
import com.hmg.notification.backends.admin.model.application.push.UpdatePushPlatformApplicationApnsDto;
import com.hmg.notification.backends.admin.model.application.push.UpdatePushPlatformApplicationGcmDto;
import com.hmg.notification.backends.admin.model.application.sms.RegisterSmsApplicationDto;
import com.hmg.notification.backends.admin.model.application.sms.UpdateSmsApplicationSenderNumberDto;
import com.hmg.notification.backends.admin.model.nhn.sms.SmsSenderNumberStatusDetailDto;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.constraints.annotation.Uuid;
import com.hmg.notification.base.common.dto.admin.UserTag;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.PhaseType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsSenderNumberStatusResult;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetPropertyType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.EmailException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.common.utils.EmailUtils;
import com.hmg.notification.base.common.utils.UserTagUtils;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApiKeyListResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.ApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.TypedApplicationResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailApplicationWithSecurityAttributesResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.email.EmailLocalPartResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.kakaotalk.KakaotalkApplicationWithChannelStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.push.PushApplicationWithCertificateStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.SmsApplicationAwsCandidateResponse;
import com.hmg.notification.integration.api.admin.model.communication.applications.sms.SmsApplicationWithStatusResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.ProductListResponse;
import com.hmg.notification.integration.api.admin.model.communication.product.ProductResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerListResponse;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerRequest;
import com.hmg.notification.integration.api.admin.model.communication.vendor.VendorPayerResponse;
import com.hmg.notification.integration.api.admin.model.dto.RegisterProductDto;
import com.hmg.notification.integration.api.admin.model.dto.UpdateApplicationDto;
import com.hmg.notification.integration.api.admin.model.dto.UpdateProductMetaDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class AdminApiService {

  private static final Pattern UUID_REGEX_PATTERN =
      Pattern.compile(
          "^([0-9a-fA-F]{8})-([0-9a-fA-F]{4})-([0-9a-fA-F]{4})-([0-9a-fA-F]{4})-([0-9a-fA-F]{12})$");
  private static final Pattern LOCAL_PART_PATTERN =
      Pattern.compile(
          "(?:[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]++(?:\\.[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]++)*+|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*+\")"
      );

  private final AdminService adminService;

  public AdminApiService(@NonNull final AdminService adminService) {
    this.adminService = adminService;
  }

  public ProductResponse registerProduct(
      @NotBlank final String name,
      @NotBlank final String description,
      @NotBlank final String phase,
      @NotBlank final String corpNo,
      @NotBlank final String gmdmCode) {
    final var registerProduct = RegisterProductDto.builder()
        .name(name)
        .description(description)
        .phase(EnumUtils.getEnumIgnoreCase(PhaseType.class, phase))
        .corpNo(corpNo)
        .gmdmCode(gmdmCode)
        .build();
    final var product = adminService.registerProduct(registerProduct);

    return toResponse(product);
  }

  public ProductResponse updateProductMeta(
      @Uuid @NotNull final String productId,
      @NotBlank final String name,
      @NotBlank final String description,
      @NotBlank final String corpNo,
      @NotBlank final String gmdmCode) {
    final var updateProduct = UpdateProductMetaDto.builder()
        .productId(UUID.fromString(productId))
        .name(name)
        .description(description)
        .corpNo(corpNo)
        .gmdmCode(gmdmCode)
        .build();
    final var product = adminService.updateProductMeta(updateProduct);

    return toResponse(product);
  }

  public ProductResponse deleteProduct(@Uuid @NotNull final String productId) {
    final var product = adminService.deleteProduct(UUID.fromString(productId));

    return toResponse(product);
  }

  public VendorPayerListResponse getVendorPayers(
      final String notificationType,
      final String applicationRegion) {
    final var _notificationType = EnumUtils.getEnumIgnoreCase(NotificationType.class, notificationType);
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, applicationRegion);
    final var vendorPayers = adminService.getVendorPayersByFilters(_notificationType, _applicationRegion);

    return toVendorPayersResponse(vendorPayers);
  }

  public VendorPayerResponse getVendorPayer(final Long payerId) {
    final var vendorPayer = adminService.getVendorPayerById(payerId);

    return toResponse(vendorPayer);
  }

  public VendorPayerResponse insertVendorPayer(final VendorPayerRequest request) {
    final var dto = fromRequest(request);
    final var result = adminService.insertVendorPayer(dto);

    return toResponse(result);
  }

  public VendorPayerResponse updateVendorPayer(
      final Long payerId,
      final VendorPayerRequest request) {
    final var dto = fromRequest(request);
    final var result = adminService.updateVendorPayer(payerId, dto);

    return toResponse(result);
  }

  public void deleteVendorPayer(final Long payerId) {
    adminService.deleteVendorPayer(payerId);
  }

  @Transactional
  public ApplicationResponse registerPushApplication(
      final String productId,
      final Long payerId,
      final String applicationRegion,
      final String vendorRegion,
      final String name,
      final String description,
      final String apnsTeamId,
      final String apnsBundleId,
      final String apnsSigningKeyId,
      final Boolean apnsSandbox,
      final MultipartFile apnsSigningKeyFile,
      final MultipartFile gcmServiceKeyFile,
      final Set<String> sectors) {
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, applicationRegion);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = adminService.getVendorPayerById(payerId);
    if (vendorPayer == null ||
        !adminService.validateVendorAcceptable(vendorPayer, NotificationType.PUSH, _applicationRegion, _vendorRegion)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    String apnsSigningKeyContent = null, gcmServiceKeyContent = null;
    try {
      if (apnsSigningKeyFile != null) {
        apnsSigningKeyContent = new String(apnsSigningKeyFile.getInputStream().readAllBytes());
      }
    } catch (final IOException e) {
      throw AdminException.of(
          "Failed to read APNS credential file content",
          ErrorType.PUSH_APPLICATION_UPDATING_APNS_ERROR);
    }
    try {
      if (gcmServiceKeyFile != null) {
        gcmServiceKeyContent = new String(gcmServiceKeyFile.getInputStream().readAllBytes());
      }
    } catch (final IOException e) {
      throw AdminException.of(
          "Failed to read GCM credential file content",
          ErrorType.PUSH_APPLICATION_UPDATING_GCM_ERROR);
    }
    final var registerPushApplication = RegisterPushApplicationDto.builder()
        .productId(UUID.fromString(productId))
        .vendorPayer(vendorPayer)
        .applicationRegion(_applicationRegion)
        .vendorRegion(_vendorRegion)
        .name(name)
        .description(description)
        .apns(UpdatePushPlatformApplicationApnsDto.of(
            apnsTeamId,
            apnsBundleId,
            apnsSigningKeyId,
            apnsSigningKeyContent,
            apnsSandbox))
        .gcm(UpdatePushPlatformApplicationGcmDto.of(gcmServiceKeyContent))
        .sectors(sectors)
        .build();
    final var pushApplication = adminService.registerPushApplication(registerPushApplication);

    return toResponse(pushApplication);
  }

  public PushApplicationWithCertificateStatusResponse getPushApplication(
      final UUID applicationId) {
    final var application = adminService.getPushApplication(applicationId);
    final var apiKeys = adminService.getAllApiKeysFromApplicationId(applicationId);
    final var apnsStatus = adminService.isPushApplicationApnsEnabled(applicationId);
    final var gcmStatus = adminService.isPushApplicationGcmEnabled(applicationId);

    return toResponse(application, apiKeys, apnsStatus, gcmStatus);
  }

  public ApplicationResponse updatePushApplication(
      @Uuid @NotNull final String applicationId,
      final String name,
      final String description,
      final String region,
      final Set<String> sectors) {
    final var updateApplicationMeta = UpdateApplicationDto.builder()
        .applicationId(UUID.fromString(applicationId))
        .name(name)
        .description(description)
        .region(EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, region))
        .sectors(sectors)
        .build();
    final var application = adminService.updatePushApplicationMeta(updateApplicationMeta);

    adminService.getEnabledApiKeysFromApplicationId(application.applicationId())
        .forEach(apiKey -> adminService.refreshApiKey(application.applicationId(), apiKey));

    return toResponse(application);
  }

  public void deletePushApplication(@Uuid @NotNull final String applicationId) {
    adminService.deletePushApplication(UUID.fromString(applicationId));
  }

  public ApplicationResponse updatePushApplicationApns(
      @Uuid @NotNull final String applicationId,
      @NotNull final Boolean sandbox,
      @NotNull final String teamId,
      @NotNull final String bundleId,
      @NotNull final String signingKeyId,
      @NotNull final MultipartFile signingKeyFile) {
    String signingKeyContent = null;
    try {
      if (signingKeyFile != null) {
        signingKeyContent = new String(signingKeyFile.getInputStream().readAllBytes());
      }
    } catch (final IOException e) {
      throw AdminException.of(
          "Failed to read APNS credential file content",
          ErrorType.PUSH_APPLICATION_UPDATING_APNS_ERROR);
    }
    final var update = UpdatePushPlatformApplicationApnsDto.of(
        UUID.fromString(applicationId),
        teamId,
        bundleId,
        signingKeyId,
        signingKeyContent,
        sandbox);
    final var pushApplication = adminService.updatePushApplicationApns(update);

    return toResponse(pushApplication);
  }

  public ApplicationResponse updatePushApplicationGcm(
      @Uuid @NotNull final String applicationId,
      @NotNull final MultipartFile serviceKeyFile) {
    String serviceKeyContent = null;
    try {
      if (serviceKeyFile != null) {
        serviceKeyContent = new String(serviceKeyFile.getInputStream().readAllBytes());
      }
    } catch (final IOException e) {
      throw AdminException.of(
          "Failed to read GCM credential file content",
          ErrorType.PUSH_APPLICATION_UPDATING_GCM_ERROR);
    }
    final var update = UpdatePushPlatformApplicationGcmDto.of(
        UUID.fromString(applicationId),
        serviceKeyContent);
    final var pushApplication = adminService.updatePushApplicationGcm(update);

    return toResponse(pushApplication);
  }

  public ApplicationResponse registerEmailApplication(
      final String productId,
      final Long payerId,
      final String applicationRegion,
      final String vendorRegion,
      final String name,
      final String description,
      final String fromEmail,
      final String fromName,
      final Boolean isDomainOnly,
      final Set<String> sectors) {
    final var domain = EmailUtils.parseDomain(fromEmail);
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, applicationRegion);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = adminService.getVendorPayerById(payerId);
    if (vendorPayer == null ||
        !adminService.validateVendorAcceptable(vendorPayer, NotificationType.EMAIL, _applicationRegion, _vendorRegion)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    final var registerEmailApplication = RegisterEmailApplicationDto.builder()
        .productId(UUID.fromString(productId))
        .vendorPayer(vendorPayer)
        .applicationRegion(_applicationRegion)
        .vendorRegion(_vendorRegion)
        .name(name)
        .description(description)
        .fromEmail(BooleanUtils.isTrue(isDomainOnly) ? domain : fromEmail)
        .fromName(fromName)
        .fromArn(adminService.checkAndInitializeSesArn(vendorPayer, domain, _applicationRegion))
        .vendorPayer(vendorPayer)
        .isDomainOnly(isDomainOnly)
        .sectors(sectors)
        .build();

    final var emailApplication = adminService.registerEmailApplication(registerEmailApplication);

    return toResponse(emailApplication);
  }

  public EmailApplicationWithSecurityAttributesResponse getEmailApplication(
      final UUID applicationId) {
    final var application = adminService.getEmailApplication(applicationId);
    final var apiKeys = adminService.getAllApiKeysFromApplicationId(applicationId);
    final var securityAttributes = adminService.getEmailSecurityAttributes(application.fromArn());

    return toResponse(application, apiKeys, securityAttributes);
  }

  public void deleteEmailApplication(@Uuid @NotNull final UUID applicationId) {
    adminService.deleteEmailApplication(applicationId);
  }

  public ApplicationResponse updateEmailApplication(
      @Uuid @NotNull final UUID applicationId,
      final String name,
      final String description,
      final String region,
      final Set<String> sectors,
      final Long payerId,
      final String vendorRegion) {
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, region);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = adminService.getVendorPayerById(payerId);
    if (vendorPayer == null ||
        !adminService.validateVendorAcceptable(vendorPayer, NotificationType.EMAIL, _applicationRegion, _vendorRegion)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    final var updateEmailApplication = UpdateApplicationDto.builder()
        .applicationId(applicationId)
        .name(name)
        .description(description)
        .region(EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, region))
        .sectors(sectors)
        .vendorPayer(vendorPayer)
        .vendorRegion(EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion))
        .build();

    final var application = adminService.updateEmailApplicationMeta(updateEmailApplication);

    adminService.getEnabledApiKeysFromApplicationId(application.applicationId())
        .forEach(apiKey -> adminService.refreshApiKey(application.applicationId(), apiKey));

    return toResponse(application);
  }

  public ApplicationResponse updateEmailApplicationFrom(
      @NotNull final UUID applicationId,
      @NotBlank final String fromEmail,
      final String fromName,
      final Boolean isDomainOnly) {
    var application = adminService.getEmailApplication(applicationId);
    var domain = EmailUtils.parseDomain(fromEmail);

    final var emailApplicationFrom = UpdateEmailApplicationFromDto.builder()
        .applicationId(applicationId)
        .fromArn(adminService.checkAndInitializeSesArn(application.vendorPayer(), domain, application.applicationRegion()))
        .fromEmail(BooleanUtils.isTrue(isDomainOnly) ? domain : fromEmail)
        .fromName(fromName)
        .isDomainOnly(isDomainOnly)
        .build();

    final var emailApplication = adminService.updateEmailApplicationFrom(emailApplicationFrom);

    return toResponse(emailApplication);
  }

  public ApplicationResponse registerSmsApplication(
      final String productId,
      final Long payerId,
      final String applicationRegion,
      final String vendorRegion,
      final String name,
      final String description,
      final String senderNumber,
      final String awsResourceName,
      final Boolean internationalSendingEnabled,
      final SmsTargetType smsTargetType,
      final SmsTargetPropertyType smsTargetPropertyType,
      final Set<String> sectors) {
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, applicationRegion);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = adminService.getVendorPayerById(payerId);
    if (vendorPayer == null ||
        !adminService.validateVendorAcceptable(vendorPayer, NotificationType.SMS, _applicationRegion, _vendorRegion)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    final var registerSmsApplication = RegisterSmsApplicationDto.builder()
        .productId(UUID.fromString(productId))
        .vendorPayer(vendorPayer)
        .applicationRegion(_applicationRegion)
        .vendorRegion(_vendorRegion)
        .name(name)
        .description(description)
        .senderNumber(senderNumber)
        .awsResourceName(awsResourceName)
        .internationalSendingEnabled(internationalSendingEnabled)
        .smsTargetType(smsTargetType)
        .smsTargetPropertyType(smsTargetPropertyType)
        .sectors(sectors)
        .build();

    final var smsApplication = adminService.registerSmsApplication(registerSmsApplication);

    return toResponse(smsApplication);
  }

  public List<SmsApplicationAwsCandidateResponse> getSmsApplicationAwsCandidates() {
    final var candidates = adminService.getResourceOwners(
        ResourceType.SMS_APPLICATION_SENDER_NUMBER,
        VendorType.AWS);

    return Streams.of(candidates)
        .map(candidate -> SmsApplicationAwsCandidateResponse.builder()
            .senderNumber(candidate.resource())
            .arn(candidate.referenceId())
            .payer(candidate.payer())
            .build())
        .toList();
  }

  public SmsApplicationWithStatusResponse getSmsApplication(
      final UUID applicationId,
      final Set<String> sectors) {
    final var application = adminService.getSmsApplication(applicationId);

    if (!PredefinedSector.isApproved(application.sectors(), sectors)) {
      throw SmsException.of(
          "Failed to load sms application; " + application,
          ErrorType.SMS_APPLICATION_LOAD_ERROR);
    }

    final var apiKeys = adminService.getAllApiKeysFromApplicationId(applicationId);
    SmsSenderNumberStatusResult status = SmsSenderNumberStatusDetailDto.builder()
        .use(true)
        .block(false)
        .build();

//    if (application.smsTargetType() == SmsTargetType.NHN) {
//      status = adminService.getSmsStatus(application.senderNumber());
//    }

    return toResponse(application, apiKeys, status);
  }

  public void deleteSmsApplication(@Uuid @NotNull final String applicationId) {
    adminService.deleteSmsApplication(UUID.fromString(applicationId));
  }

  public ApplicationResponse updateSmsApplication(
      @Uuid @NotNull final String applicationId,
      final String name,
      final String description,
      final String region,
      final Set<String> sectors,
      final Long payerId,
      final String vendorRegion) {
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, region);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = adminService.getVendorPayerById(payerId);
    if (vendorPayer == null ||
        !adminService.validateVendorAcceptable(vendorPayer, NotificationType.SMS, _applicationRegion, _vendorRegion)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    final var updateSmsApplication = UpdateApplicationDto.builder()
        .applicationId(UUID.fromString(applicationId))
        .name(name)
        .description(description)
        .region(EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, region))
        .sectors(sectors)
        .vendorPayer(vendorPayer)
        .vendorRegion(EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion))
        .build();

    final var application = adminService.updateSmsApplicationMeta(updateSmsApplication);

    adminService.getEnabledApiKeysFromApplicationId(application.applicationId())
        .forEach(apiKey -> adminService.refreshApiKey(application.applicationId(), apiKey));

    return toResponse(application);
  }

  public ApplicationResponse updateSmsApplicationSenderNumber(
      @Uuid @NotNull final String applicationId,
      @NotBlank final String senderNumber,
      @NonNull final SmsTargetType smsTargetType,
      final SmsTargetPropertyType smsTargetPropertyType,
      final Boolean internationalSendingEnabled) {
    final var updateSmsApplicationSenderNumber = UpdateSmsApplicationSenderNumberDto.builder()
        .applicationId(UUID.fromString(applicationId))
        .senderNumber(senderNumber)
        .smsTargetType(smsTargetType)
        .smsTargetPropertyType(smsTargetPropertyType)
        .internationalSendingEnabled(internationalSendingEnabled)
        .build();
    final var smsApplication = adminService.updateSmsApplicationSenderNumber(
        updateSmsApplicationSenderNumber);

    return toResponse(smsApplication);
  }

  public ApplicationResponse registerKakaotalkApplication(
      final String productId,
      final Long payerId,
      final String applicationRegion,
      final String vendorRegion,
      final String name,
      final String description,
      final String channelId,
      final String adminPhoneNumber,
      final String categoryCode,
      final Set<String> sectors) {
    final var _applicationRegion = EnumUtils.getEnumIgnoreCase(ApplicationRegion.class, applicationRegion);
    final var _vendorRegion = EnumUtils.getEnumIgnoreCase(VendorRegion.class, vendorRegion);
    final var vendorPayer = adminService.getVendorPayerById(payerId);
    if (vendorPayer == null ||
        !adminService.validateVendorAcceptable(vendorPayer, NotificationType.KAKAOTALK, _applicationRegion, _vendorRegion)) {
      throw AdminException.of(ErrorType.VENDOR_PAYER_NOT_SUPPORTED_ERROR);
    }
    final var registerKakaotalkApplication = RegisterKakaotalkApplicationDto.builder()
        .productId(UUID.fromString(productId))
        .vendorPayer(vendorPayer)
        .applicationRegion(_applicationRegion)
        .vendorRegion(_vendorRegion)
        .name(name)
        .description(description)
        .channelId(channelId)
        .adminPhoneNumber(adminPhoneNumber)
        .categoryCode(categoryCode)
        .sectors(sectors)
        .build();

    final var emailApplication = adminService.registerKakaotalkApplication(
        registerKakaotalkApplication);

    return toResponse(emailApplication);
  }

  public KakaotalkApplicationWithChannelStatusResponse getKakaotalkApplication(
      final UUID applicationId) {
    final var application = adminService.getKakaotalkApplication(applicationId);
    final var apiKeys = adminService.getAllApiKeysFromApplicationId(applicationId);
    final var channelStatus = adminService.getKakaotalkChannelStatus(application.channelId());

    return toResponse(application, apiKeys, channelStatus);
  }

  public void deleteKakaotalkApplication(@Uuid @NotNull final String applicationId) {
    adminService.deleteKakaotalkApplication(UUID.fromString(applicationId));
  }

  public ApplicationResponse updateKakaotalkApplication(
      @Uuid @NotNull final String applicationId,
      final String name,
      final String description) {
    final var updateKakaotalkApplication = UpdateApplicationDto.builder()
        .applicationId(UUID.fromString(applicationId))
        .name(name)
        .description(description)
        .build();

    final var kakaotalkApplication = adminService.updateKakaotalkApplicationMeta(
        updateKakaotalkApplication);

    return toResponse(kakaotalkApplication);
  }

  public ApplicationResponse updateKakaotalkApplicationChannel(
      @Uuid @NotNull String applicationId,
      String channelId,
      String adminPhoneNumber,
      String categoryCode) {
    final var updateKakaotalkApplicationChannel = UpdateKakaotalkApplicationChannelMetaDto.builder()
        .applicationId(UUID.fromString(applicationId))
        .channelId(channelId)
        .adminPhoneNumber(adminPhoneNumber)
        .categoryCode(categoryCode)
        .build();
    final var application = adminService.updateKakaotalkApplicationChannel(
        updateKakaotalkApplicationChannel);

    adminService.getEnabledApiKeysFromApplicationId(application.applicationId())
        .forEach(apiKey -> adminService.refreshApiKey(application.applicationId(), apiKey));

    return toResponse(application);
  }

  public ApplicationResponse authenticateKakaotalkApplicationChannel(
      @Uuid @NotNull String applicationId,
      @NotNull String token) {
    final var kakotalkApplication = adminService.authenticateKakaotalkApplication(
        UUID.fromString(applicationId), token);

    return toResponse(kakotalkApplication);
  }

  public ProductListResponse getAllProducts(final List<String> productIds, final String corpNo) {
    final var products = adminService.getAllProducts(Streams.of(productIds)
        .map(UUID::fromString)
        .toList(), corpNo);

    return toResponse(products);
  }

  private static boolean isValidUuid(String uuidString) {
    if (Objects.isNull(uuidString)) {
      return false;
    }

    final var matcher = UUID_REGEX_PATTERN.matcher(uuidString);
    return matcher.matches();
  }

  public List<TypedApplicationResponse> getAllApplications(final String productId) {
    final var applications = adminService.getAllApplications(UUID.fromString(productId));

    return applications.stream().map(CommunicationUtils::toResponse).toList();
  }

  public ApiKeyListResponse getAllApiKeys(@Uuid @NotNull final String productId) {
    final var apiKeys = adminService.getAllApiKeys(UUID.fromString(productId));

    return toResponse(apiKeys);
  }

  public String generateApiKey(
      @Uuid @NotNull final String productId,
      @Uuid @NotNull final String applicationId) {
    return adminService.generateApiKey(UUID.fromString(productId), UUID.fromString(applicationId))
        .toString();
  }

  public void activateApiKey(
      @Uuid @NotNull final String productId,
      @Uuid @NotNull final String apiKey) {
    adminService.enableApiKey(UUID.fromString(productId), UUID.fromString(apiKey));
  }

  public void deactivateApiKey(
      @Uuid @NotNull final String productId,
      @Uuid @NotNull final String apiKey) {
    adminService.disableApiKey(UUID.fromString(productId), UUID.fromString(apiKey));
  }

  public EmailLocalPartResponse registerLocalPart(
      @Uuid @NotNull final UUID applicationId,
      @NotNull final String localPart,
      @NotNull final String fromName
  ) {
    var application = getEmailApplication(applicationId);

    if (BooleanUtils.isNotTrue(application.isDomainOnly())) {
      throw EmailException.of("This application can't use local-part feature. Please contact to hmg-Notification admin",
          ErrorType.EMAIL_APPLICATIONS_LOCAL_PART_NOT_ALLOWED_ERROR);
    }

    var result = adminService.registerLocalPart(applicationId, localPart, fromName);

    return toResponse(result);
  }

}
