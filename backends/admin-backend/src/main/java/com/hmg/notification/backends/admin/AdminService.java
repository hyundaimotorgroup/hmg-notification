package com.hmg.notification.backends.admin;

import com.hmg.notification.backends.admin.model.application.TypedApplicationDetailDto;
import com.hmg.notification.backends.admin.model.application.push.RegisterPushApplicationDto;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.AuthenticateSenderProfileRequest;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.KakaotalkChannelStatusDetailDto;
import com.hmg.notification.backends.admin.model.nhn.kakaotalk.RegisterSenderProfileRequest;
import com.hmg.notification.backends.admin.model.product.dto.ApiKeyListResultDto;
import com.hmg.notification.backends.admin.model.product.dto.ProductListResultDto;
import com.hmg.notification.backends.admin.model.push.enumerate.PushPlatformType;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.applications.TypedApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.UpdateApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailLocalPartResult;
import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailSecurityDnsAttributes;
import com.hmg.notification.base.common.dto.admin.model.applications.email.RegisterEmailApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.email.UpdateEmailApplicationFrom;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkChannelStatus;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.RegisterKakaotalkApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.UpdateKakaotalkApplicationChannelMeta;
import com.hmg.notification.base.common.dto.admin.model.applications.push.PushApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.push.UpdatePushPlatformApplicationApns;
import com.hmg.notification.base.common.dto.admin.model.applications.push.UpdatePushPlatformApplicationGcm;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.RegisterSmsApplication;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsApplicationResult;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.SmsSenderNumberStatusResult;
import com.hmg.notification.base.common.dto.admin.model.applications.sms.UpdateSmsApplicationSenderNumber;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingHistory;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyPlatform;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyPlatformResult;
import com.hmg.notification.base.common.dto.admin.model.billing.BillingKeyResult;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayer;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyListResult;
import com.hmg.notification.base.common.dto.admin.model.product.ApiKeyResult;
import com.hmg.notification.base.common.dto.admin.model.product.FullyQualifiedApiKeyResult;
import com.hmg.notification.base.common.dto.admin.model.product.ProductListResult;
import com.hmg.notification.base.common.dto.admin.model.product.ProductResult;
import com.hmg.notification.base.common.dto.admin.model.product.RegisterProduct;
import com.hmg.notification.base.common.dto.admin.model.product.UpdateProduct;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.ResourceOwnerResult;
import com.hmg.notification.base.common.dto.admin.model.resource.owner.enumerate.ResourceType;
import com.hmg.notification.base.common.dto.admin.service.AdminServiceInterface;
import com.hmg.notification.base.common.dto.sector.ResourceSector;
import com.hmg.notification.base.common.dto.sector.SectoredResource;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.utils.EmailUtils;
import com.hmg.notification.base.common.utils.UuidUtils;
import com.hmg.notification.base.domain.admin.applications.email.EmailApplicationService;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.KakaotalkApplicationService;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.model.dto.KakaotalkApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.model.dto.UpdateApplicationMetaDto;
import com.hmg.notification.base.domain.admin.applications.push.PushApplicationService;
import com.hmg.notification.base.domain.admin.applications.push.model.dto.PushApplicationDetailDto;
import com.hmg.notification.base.domain.admin.applications.sms.SmsApplicationService;
import com.hmg.notification.base.domain.admin.applications.sms.model.dto.SmsApplicationDetailDto;
import com.hmg.notification.base.domain.admin.billings.BillingHistoryService;
import com.hmg.notification.base.domain.admin.billings.BillingKeyService;
import com.hmg.notification.base.domain.admin.billings.model.dto.BillingKeyPlatformDetailDto;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.admin.product.model.dto.ApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.CreateProductDto;
import com.hmg.notification.base.domain.admin.product.model.dto.FullyQualifiedApiKeyDetailDto;
import com.hmg.notification.base.domain.admin.product.model.dto.SafeSearchByBillingKeyDto;
import com.hmg.notification.base.domain.admin.product.model.dto.SafeSearchByBillingKeyPlatformDto;
import com.hmg.notification.base.domain.admin.product.model.dto.UpdateProductMetaDto;
import com.hmg.notification.base.domain.admin.resource.owner.ResourceOwnerService;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.sms.record.SmsRecordService;
import com.hmg.notification.infra.datasource.redis.aop.cache.RedisCacheable;
import com.hmg.notification.infra.datasource.redis.aop.cache.enumerate.EvictionMode;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import software.amazon.awssdk.services.sesv2.model.NotFoundException;

@Slf4j
@Validated
@Service
public class AdminService implements AdminServiceInterface {

  private final AwsPushAdminClient awsPushAdminClient;
  private final AwsEmailAdminClient awsEmailAdminClient;
  private final AwsSmsAdminClient awsSmsAdminClient;
  private final ProductService productService;
  private final VendorPayerService vendorPayerService;
  private final PushApplicationService pushApplicationService;
  private final EmailApplicationService emailApplicationService;
  private final SmsApplicationService smsApplicationService;
  private final KakaotalkApplicationService kakaotalkApplicationService;
  private final ResourceSectorService resourceSectorService;
  private final NhnKtbAdminClient nhnKtbAdminClient;
  private final NhnSmsAdminClient nhnSmsAdminClient;
  private final BillingKeyService billingKeyService;
  private final BillingHistoryService billingHistoryService;
  private final SmsRecordService smsRecordService;
  private final ResourceOwnerService resourceOwnerService;

  @Autowired(required = false)
  AdminService(
      @Nullable final AwsPushAdminClient awsPushAdminClient,
      @Nullable final AwsEmailAdminClient awsEmailAdminClient,
      @Nullable final AwsSmsAdminClient awsSmsAdminClient,
      @NonNull final ProductService productService,
      @NonNull final VendorPayerService vendorPayerService,
      @NonNull final PushApplicationService pushApplicationService,
      @NonNull final EmailApplicationService emailApplicationService,
      @NonNull final SmsApplicationService smsApplicationService,
      @NonNull final KakaotalkApplicationService kakaotalkApplicationService,
      @NonNull final ResourceSectorService resourceSectorService,
      @NonNull final NhnKtbAdminClient nhnKtbAdminClient,
      @NonNull final NhnSmsAdminClient nhnSmsAdminClient,
      @NonNull final BillingKeyService billingKeyService,
      @NonNull final BillingHistoryService billingHistoryService,
      @NotNull final SmsRecordService smsRecordService,
      @NotNull final ResourceOwnerService resourceOwnerService) {
    this.awsPushAdminClient = awsPushAdminClient;
    this.awsEmailAdminClient = awsEmailAdminClient;
    this.awsSmsAdminClient = awsSmsAdminClient;
    this.productService = productService;
    this.vendorPayerService = vendorPayerService;
    this.pushApplicationService = pushApplicationService;
    this.emailApplicationService = emailApplicationService;
    this.smsApplicationService = smsApplicationService;
    this.kakaotalkApplicationService = kakaotalkApplicationService;
    this.resourceSectorService = resourceSectorService;
    this.nhnKtbAdminClient = nhnKtbAdminClient;
    this.nhnSmsAdminClient = nhnSmsAdminClient;
    this.billingKeyService = billingKeyService;
    this.billingHistoryService = billingHistoryService;
    this.smsRecordService = smsRecordService;
    this.resourceOwnerService = resourceOwnerService;
  }

  private Set<String> applySector(
      @NotNull final SectoredResource resource,
      @NotEmpty final Set<String> sectors) {
    final List<? extends ResourceSector> resourceSectors;
    if (!PredefinedSector.containsPrivileged(sectors)) {
      resourceSectors = resourceSectorService.replaceAll(
          resource,
          PredefinedSector.PRIVILEGED_SECTORS);
    } else {
      resourceSectors = resourceSectorService.replaceAll(resource, sectors);
    }

    return Streams.of(resourceSectors).map(ResourceSector::name).collect(Collectors.toSet());
  }

  @Transactional
  public ProductResult registerProduct(@NotNull final RegisterProduct registerProduct) {
    final var createProduct = CreateProductDto.builder()
        .name(registerProduct.name())
        .description(registerProduct.description())
        .phase(registerProduct.phase())
        .corpNo(registerProduct.corpNo())
        .gmdmCode(registerProduct.gmdmCode())
        .build();
    return productService.create(createProduct);
  }

  public ProductResult updateProductMeta(@NotNull final UpdateProduct updateProduct) {
    final var updateProductMeta = UpdateProductMetaDto.builder()
        .name(updateProduct.name())
        .description(updateProduct.description())
        .corpNo(updateProduct.corpNo())
        .gmdmCode(updateProduct.gmdmCode())
        .build();
    return productService.updateMeta(updateProduct.productId(), updateProductMeta);
  }

  @Cacheable("productValidation")
  public ProductResult getProductFromId(@NotNull final UUID productId) {
    return productService.getDetailFromId(productId);
  }

  public ProductListResult getAllProducts(final List<@NotNull UUID> productIds) {
    final var products = productService.getAll(productIds);

    return ProductListResultDto.builder().products(products).build();
  }

  public ProductListResult getAllProducts(final List<@NotNull UUID> productIds, final String corpNo) {
    final var products = productService.getAll(productIds, corpNo);

    return ProductListResultDto.builder().products(products).build();
  }

  public List<? extends TypedApplicationResult> getAllApplications(final @NotNull UUID productId) {
    final var pushApplications = pushApplicationService.getFromProductId(productId)
        .stream()
        .map(application -> TypedApplicationDetailDto.of(ApplicationType.PUSH, application))
        .toList();
    final var emailApplications = emailApplicationService.getFromProductId(productId)
        .stream()
        .map(application -> TypedApplicationDetailDto.of(ApplicationType.EMAIL, application))
        .toList();
    final var smsApplications = smsApplicationService.getFromProductId(productId)
        .stream()
        .map(application -> TypedApplicationDetailDto.of(ApplicationType.SMS, application))
        .toList();
    final var kakaotalkApplications = kakaotalkApplicationService.getFromProductId(productId)
        .stream()
        .map(application -> TypedApplicationDetailDto.of(ApplicationType.KAKAOTALK, application))
        .toList();

    return Stream.<List<? extends TypedApplicationResult>>of(
            pushApplications,
            emailApplications,
            smsApplications,
            kakaotalkApplications)
        .flatMap(Collection::stream)
        .toList();
  }

  public ProductResult deleteProduct(@NotNull final UUID productId) {
    return productService.disable(productId);
  }

  public ApiKeyListResult getAllApiKeys(@NotNull final UUID productId) {
    final var apiKeys = productService.getApiKeys(productId);

    return ApiKeyListResultDto.builder().apiKeys(apiKeys).build();
  }

  public List<? extends ApiKeyResult> getAllApiKeysFromApplicationId(
      @NotNull final UUID applicationId) {
    return productService.getAllApiKeysFromApplicationId(applicationId);
  }

  public List<UUID> getEnabledApiKeysFromApplicationId(@NotNull final UUID applicationId) {
    return productService.getEnabledApiKeysFromApplicationId(applicationId)
        .stream()
        .map(ApiKeyDetailDto::apiKey)
        .toList();
  }

  public UUID generateApiKey(@NotNull final UUID productId, @NotNull final UUID applicationId) {
    return productService.addApiKey(productId, applicationId);
  }

  @RedisCacheable(key = /*language=SpEL*/ "'auth:' + #apiKey", returnType = FullyQualifiedApiKeyDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public FullyQualifiedApiKeyResult enableApiKey(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    final var apiKeyDto = productService.updateApiKeyState(productId, apiKey, true);

    return productService.getApiKey(apiKeyDto.productId(), apiKeyDto.apiKey());
  }

  @RedisCacheable(key = /*language=SpEL*/ "'auth:' + #apiKey", returnType = FullyQualifiedApiKeyDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public FullyQualifiedApiKeyResult refreshApiKey(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    return productService.getApiKey(productId, apiKey);
  }

  @RedisCacheable(key = /*language=SpEL*/ "'auth:' + #apiKey", global = true, eviction = EvictionMode.DROP)
  public void disableApiKey(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    productService.updateApiKeyState(productId, apiKey, false);
  }


  //  @Cacheable("apiKeyValidation")
  public boolean validate(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    return productService.validateApiKey(productId, apiKey);
  }

  //  @Cacheable("apiKeyValidation")
  @RedisCacheable(key = /*language=SpEL*/ "'auth:' + #apiKey", returnType = FullyQualifiedApiKeyDetailDto.class, readThrough = true)
  public FullyQualifiedApiKeyResult getApiKey(@NotNull final UUID productId, @NotNull final UUID apiKey) {
    return productService.getApiKey(productId, apiKey);
  }

  @Transactional(readOnly = true)
  public List<? extends VendorPayerResult> getVendorPayersByFilters(
      final NotificationType notificationType,
      final ApplicationRegion applicationRegion) {
    return vendorPayerService.getByFilters(notificationType, applicationRegion);
  }

  @Transactional(readOnly = true)
  public VendorPayerResult getVendorPayerById(final Long payerId) {
    return vendorPayerService.getById(payerId);
  }

  public Boolean validateVendorAcceptable(
      final VendorPayer vendorPayer,
      final NotificationType notificationType,
      final ApplicationRegion applicationRegion,
      final VendorRegion vendorRegion) {
    return VendorPayerService.validateVendorAcceptable(vendorPayer, notificationType, applicationRegion, vendorRegion);
  }

  @Transactional
  public VendorPayerResult insertVendorPayer(final VendorPayer vendorPayer) {
    return vendorPayerService.insert(vendorPayer);
  }

  @Transactional
  public VendorPayerResult updateVendorPayer(final Long payerId, final VendorPayer vendorPayer) {
    return vendorPayerService.update(payerId, vendorPayer);
  }

  @Transactional
  public void deleteVendorPayer(final Long payerId) {
    vendorPayerService.delete(payerId);
  }

  @Transactional
  public PushApplicationResult registerPushApplication(
      @NotNull final RegisterPushApplicationDto registerPushApplication) {
    final var application = pushApplicationService.create(registerPushApplication.toCreateApplication());

    final var apiKey = productService.addApiKey(
        application.productId(),
        application.applicationId());

    final var storedSectors = applySector(
        application.toResource(),
        registerPushApplication.sectors());

    if (registerPushApplication.apns() != null) {
      updatePushApplicationApns(application, registerPushApplication.apns());
    }
    if (registerPushApplication.gcm() != null) {
      updatePushApplicationGcm(application, registerPushApplication.gcm());
    }

    productService.updateApiKeyState(application.productId(), apiKey, true);

    return application.toBuilder().sectors(storedSectors).build();
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #applicationId", returnType = PushApplicationDetailDto.class, readThrough = true)
  public PushApplicationResult getPushApplication(
      @NotNull final UUID applicationId) {
    return pushApplicationService.getFromId(applicationId);
  }

  public List<? extends PushApplicationResult> getPushApplications(
      @NotNull final UUID productId,
      @NotNull final ApplicationRegion region) {
    return pushApplicationService.getFromProductId(productId, region);
  }


  public List<? extends PushApplicationResult> getPushApplications(List<UUID> applicationIds) {
    return pushApplicationService.getFromIds(applicationIds);
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #updateApplication.applicationId", returnType = PushApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public PushApplicationResult updatePushApplicationMeta(
      @NotNull final UpdateApplication updateApplication) {
    final var updatePushApplication = UpdateApplicationMetaDto.builder()
        .name(updateApplication.name())
        .description(updateApplication.description())
        .region(updateApplication.region())
        .build();
    final var updatedApplication = pushApplicationService.updateMeta(
        updateApplication.applicationId(),
        updatePushApplication);

    final var storedSectors = applySector(
        updatedApplication.toResource(),
        updatedApplication.sectors());

    return updatedApplication.toBuilder().sectors(storedSectors).build();
  }

  public Boolean isPushApplicationApnsEnabled(final UUID applicationId) {
    final var application = pushApplicationService.getFromId(applicationId);
    return awsPushAdminClient.isPlatformApplicationEnabled(application.apnsAwsPlatformApplicationArn());
  }

  public Boolean isPushApplicationGcmEnabled(final UUID applicationId) {
    final var application = pushApplicationService.getFromId(applicationId);
    return awsPushAdminClient.isPlatformApplicationEnabled(application.gcmAwsPlatformApplicationArn());
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #applicationId", global = true, eviction = EvictionMode.DROP)
  public void deletePushApplication(@NotNull final UUID applicationId) {
    final var application = pushApplicationService.disable(applicationId);

    resourceSectorService.disable(
        application.productId(),
        ApplicationType.PUSH,
        SectoredResourceType.APPLICATION,
        application.applicationId());
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #update.applicationId", returnType = PushApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public PushApplicationResult updatePushApplicationApns(@NotNull final UpdatePushPlatformApplicationApns update) {
    final var application = pushApplicationService.getFromId(update.applicationId());

    return updatePushApplicationApns(application, update);
  }

  private PushApplicationResult updatePushApplicationApns(
      @NotNull final PushApplicationResult application,
      final UpdatePushPlatformApplicationApns update) {
    if (update == null) {
      return null;
    }
    final var type = update.sandbox() ? PushPlatformType.APNS_SANDBOX : PushPlatformType.APNS;

    if (awsPushAdminClient.isPlatformApplicationEnabled(application, type)) {
      awsPushAdminClient.deletePlatformArn(application, type);
    }
    final var arn = awsPushAdminClient.createApnsPlatformApplication(
        application,
        update.sandbox(),
        update.teamId(),
        update.bundleId(),
        update.signingKeyId(),
        update.signingKeyContent());

    return pushApplicationService.updatePushApplicationApns(application.applicationId(), arn);
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:push:' + #updatePushApplicationPlatform.applicationId", returnType = PushApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public PushApplicationResult updatePushApplicationGcm(
      final UpdatePushPlatformApplicationGcm update) {
    final var application = pushApplicationService.getFromId(update.applicationId());

    return updatePushApplicationGcm(application, update);
  }

  private PushApplicationResult updatePushApplicationGcm(
      @NotNull final PushApplicationResult application,
      final UpdatePushPlatformApplicationGcm update) {
    if (update == null) {
      return null;
    }

    if (awsPushAdminClient.isPlatformApplicationEnabled(application, PushPlatformType.GCM)) {
      awsPushAdminClient.deletePlatformArn(application, PushPlatformType.GCM);
    }
    final var arn = awsPushAdminClient.createGcmPlatformApplication(
        application,
        update.serviceKeyJson());

    return pushApplicationService.updatePushApplicationGcm(application.applicationId(), arn);
  }

  public String checkAndInitializeSesArn(
      final VendorPayer vendorPayer,
      final String domain,
      final ApplicationRegion region) {
    String fromArn;
    try {
      fromArn = awsEmailAdminClient.getArn(vendorPayer, region, domain);
    } catch (AwsException e) {
      if (e.getCause() instanceof NotFoundException) {
        fromArn = awsEmailAdminClient.createIdentity(vendorPayer, region, domain);
        fromArn = awsEmailAdminClient.putMailFrom(fromArn);
      } else {
        throw e;
      }
    }
    return fromArn;
  }

  @Transactional
  public EmailApplicationResult registerEmailApplication(
      @NotNull final RegisterEmailApplication registerEmailApplication) {
    final var application = emailApplicationService.createApplication(
        registerEmailApplication.toCreateApplication(),
        registerEmailApplication.fromArn(),
        registerEmailApplication.fromName(),
        registerEmailApplication.fromEmail(),
        registerEmailApplication.isDomainOnly());

    final var apiKey = productService.addApiKey(
        application.productId(),
        application.applicationId());

    final var storedSectors = applySector(
        application.toResource(),
        registerEmailApplication.sectors());

    awsEmailAdminClient.createConfigurationSet(application);

    productService.updateApiKeyState(application.productId(), apiKey, true);

    return application.toBuilder().sectors(storedSectors).build();
  }

  public List<? extends EmailApplicationResult> getEmailApplications(
      @NotNull final UUID productId,
      @NotNull final ApplicationRegion region) {
    return emailApplicationService.getFromProductId(productId, region);
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:email:' + #applicationId", returnType = EmailApplicationDetailDto.class, readThrough = true)
  public EmailApplicationResult getEmailApplication(@NotNull final UUID applicationId) {
    return emailApplicationService.getFromId(applicationId);
  }

  public EmailSecurityDnsAttributes getEmailSecurityAttributes(@NotNull final String arn) {
    return awsEmailAdminClient.getSecurityDnsAttributes(arn);
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:email:' + #applicationId", global = true, eviction = EvictionMode.DROP)
  public void deleteEmailApplication(@NotNull final UUID applicationId) {
    final var application = emailApplicationService.disable(applicationId);

    resourceSectorService.disable(
        application.productId(),
        ApplicationType.EMAIL,
        SectoredResourceType.APPLICATION,
        application.applicationId());
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:email:' + #updateApplicationMeta.applicationId()", returnType = EmailApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public EmailApplicationResult updateEmailApplicationMeta(
      @NotNull final UpdateApplication updateApplicationMeta) {

    final var application = emailApplicationService.updateMeta(updateApplicationMeta);

    final var storedSectors = applySector(application.toResource(), application.sectors());

    if (updateApplicationMeta.region() != null) {
      // TODO: Configuration set defined in previous region must be deleted.
      final var fromArn = checkAndInitializeSesArn(
          application.vendorPayer(),
          EmailUtils.parseDomain(application.fromEmail()),
          application.applicationRegion());
      emailApplicationService.updateArn(application.applicationId(), fromArn);
      if (!awsEmailAdminClient.isConfigurationSetCreated(application)) {
        awsEmailAdminClient.createConfigurationSet(application);
      }
    }

    return application.toBuilder().sectors(storedSectors).build();
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:email:' + #updateEmailApplicationFrom.applicationId()", returnType = EmailApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public EmailApplicationResult updateEmailApplicationFrom(
      @NotNull final UpdateEmailApplicationFrom updateEmailApplicationFrom) {
    return emailApplicationService.updateArn(updateEmailApplicationFrom);
  }

  @Transactional
  public SmsApplicationResult registerSmsApplication(
      @NotNull final RegisterSmsApplication registerSmsApplication) {
    if (VendorType.NHN.equals(registerSmsApplication.vendorPayer().vendorType())) {
      final var nhnResult = nhnSmsAdminClient.getSenderNumberDetail(registerSmsApplication.senderNumber());
      if (nhnResult == null) {
//        throw AdminException.of(
//            "Sender number is not registered in vendor",
//            ErrorType.NHNCLOUD_SMS_SENDER_NUMBER_NOT_FOUND);
        log.warn("SMS Sender number is not registered in NHN yet; {}", registerSmsApplication);
      }
    }

    final var application = smsApplicationService.create(
        registerSmsApplication.toCreateApplication(),
        registerSmsApplication.senderNumber(),
        registerSmsApplication.awsResourceName(),
        registerSmsApplication.internationalSendingEnabled(),
        registerSmsApplication.smsTargetType(),
        registerSmsApplication.smsTargetPropertyType());

    if (VendorType.AWS.equals(registerSmsApplication.vendorPayer().vendorType())) {
      if (!awsSmsAdminClient.isConfigurationSetCreated(application)) {
        awsSmsAdminClient.createConfigurationSet(application);
      }
    }
    final var apiKey = productService.addApiKey(
        application.productId(),
        application.applicationId());

    final var storedSectors = applySector(
        application.toResource(),
        registerSmsApplication.sectors());

    productService.updateApiKeyState(application.productId(), apiKey, true);

    return application.toBuilder().sectors(storedSectors).build();
  }

  public List<? extends ResourceOwnerResult> getResourceOwners(
      final ResourceType resourceType,
      final VendorType vendor) {
    return resourceOwnerService.get(resourceType, vendor);
  }

  public List<? extends SmsApplicationResult> getSmsApplications(
      @NotNull final UUID productId,
      @NotNull final ApplicationRegion region) {
    return smsApplicationService.getFromProductId(productId, region);
  }

  //  @Cacheable(value = "smsApplication", sync = true)
  @RedisCacheable(key = /*language=SpEL*/ "'application:sms:' + #applicationId", returnType = SmsApplicationDetailDto.class, global = true, readThrough = true)
  public SmsApplicationResult getSmsApplication(@NotNull final UUID applicationId) {
    return smsApplicationService.getFromId(applicationId);
  }

  public SmsSenderNumberStatusResult getSmsStatus(@NotNull final String senderNumber) {
    final var nhnResult = nhnSmsAdminClient.getSenderNumberDetail(senderNumber);
    if (nhnResult == null) {
      throw AdminException.of(
          "Sender number is not registered in vendor",
          ErrorType.NHNCLOUD_SMS_SENDER_NUMBER_NOT_FOUND);
    }

    return nhnResult.toSmsSenderNumberStatusResult();
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:sms:' + #applicationId", global = true, eviction = EvictionMode.DROP)
  public void deleteSmsApplication(@NotNull final UUID applicationId) {
    final var application = smsApplicationService.disable(applicationId);

    resourceSectorService.disable(
        application.productId(),
        ApplicationType.SMS,
        SectoredResourceType.APPLICATION,
        application.applicationId());
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:sms:' + #updateApplication.applicationId()", returnType = SmsApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public SmsApplicationResult updateSmsApplicationMeta(
      @NotNull final UpdateApplication updateApplication) {
    final var updateApplicationMeta = UpdateApplicationMetaDto.builder()
        .name(updateApplication.name())
        .description(updateApplication.description())
        .region(updateApplication.region())
        .vendorPayer(updateApplication.vendorPayer())
        .vendorRegion(updateApplication.vendorRegion())
        .build();

    final var updatedApplication = smsApplicationService.updateMeta(
        updateApplication.applicationId(),
        updateApplicationMeta);

    if (SmsTargetType.AWS.equals(updatedApplication.smsTargetType())) {
      if (!awsSmsAdminClient.isConfigurationSetCreated(updatedApplication)) {
        awsSmsAdminClient.createConfigurationSet(updatedApplication);
      }
    }

    final var storedSectors = applySector(
        updatedApplication.toResource(),
        updatedApplication.sectors());

    return updatedApplication.toBuilder().sectors(storedSectors).build();
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:sms:' + #updateSmsApplicationSenderNumber.applicationId()", returnType = SmsApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public SmsApplicationResult updateSmsApplicationSenderNumber(
      @NotNull final UpdateSmsApplicationSenderNumber updateSmsApplicationSenderNumber) {
    if (SmsTargetType.NHN.equals(updateSmsApplicationSenderNumber.smsTargetType())) {
      final var nhnResult = nhnSmsAdminClient.getSenderNumberDetail(updateSmsApplicationSenderNumber.senderNumber());
      if (nhnResult == null) {
//        throw AdminException.of(
//            "Sender number is not registered in vendor",
//            ErrorType.NHNCLOUD_SMS_SENDER_NUMBER_NOT_FOUND);
        log.warn("SMS Sender number is not registered in NHN yet; {}", updateSmsApplicationSenderNumber);
      }
    }

    return smsApplicationService.updateSenderNumber(
        updateSmsApplicationSenderNumber.applicationId(),
        updateSmsApplicationSenderNumber.senderNumber(),
        updateSmsApplicationSenderNumber.smsTargetType(),
        updateSmsApplicationSenderNumber.smsTargetPropertyType(),
        updateSmsApplicationSenderNumber.internationalSendingEnabled());
  }

  @Transactional
  public KakaotalkApplicationResult registerKakaotalkApplication(
      @NotNull final RegisterKakaotalkApplication registerKakaotalkApplication) {
    final var application = kakaotalkApplicationService.createApplication(
        registerKakaotalkApplication.toCreateApplication());

    final var apiKey = productService.addApiKey(
        application.productId(),
        application.applicationId());

    final var storedSectors = applySector(
        application.toResource(),
        registerKakaotalkApplication.sectors());

    final var applicationId = application.applicationId();
    final var channelId = registerKakaotalkApplication.channelId();
    final var adminPhoneNumber = registerKakaotalkApplication.adminPhoneNumber();
    final var categoryCode = registerKakaotalkApplication.categoryCode();

    var updatedApplication = kakaotalkApplicationService.updateChannelMeta(
        applicationId,
        channelId,
        adminPhoneNumber,
        categoryCode);

    final var request = RegisterSenderProfileRequest.of(channelId, adminPhoneNumber, categoryCode);
    final var sender = nhnKtbAdminClient.getSenderProfile(channelId);
    if (sender == null) {
      nhnKtbAdminClient.registerSenderProfile(request);
    } else if (StringUtils.isNotBlank(sender.senderKey())) {
      updatedApplication = kakaotalkApplicationService.updateChannelSenderKey(
          applicationId,
          sender.senderKey());
    } else {
      throw AdminException.of(
          "Kakaotalk channel is not ready to send message",
          ErrorType.KAKAOTALK_APPLICATION_CHANNEL_NOT_READY_TO_SEND);
    }

    productService.updateApiKeyState(application.productId(), apiKey, true);

    return updatedApplication.toBuilder().sectors(storedSectors).build();
  }

  public List<? extends KakaotalkApplicationResult> getKakaotalkApplications(
      @NotNull final UUID productId,
      @NonNull final ApplicationRegion region) {
    return kakaotalkApplicationService.getFromProductId(productId, region);
  }

  //  @Cacheable(value = "kakaotalkApplication", sync = true)
  @RedisCacheable(key = /*language=SpEL*/ "'application:kakaotalk:' + #applicationId", returnType = KakaotalkApplicationDetailDto.class, readThrough = true)
  public KakaotalkApplicationResult getKakaotalkApplication(@NotNull final UUID applicationId) {
    return kakaotalkApplicationService.getFromId(applicationId);
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:kakaotalk:' + #applicationId", returnType = KakaotalkApplicationDetailDto.class, readThrough = true)
  public KakaotalkApplicationResult getKakaotalkApplicationFromId(@NotNull final UUID applicationId) {
    return kakaotalkApplicationService.getFromId(applicationId);
  }

  public KakaotalkChannelStatus getKakaotalkChannelStatus(@NotNull final String channelId) {
    final var channelStatus = nhnKtbAdminClient.getSenderProfile(channelId);
    if (channelStatus == null) {
      return KakaotalkChannelStatusDetailDto.builder()
          .status(null)
          .statusName("Channel is not registered yet")
          .build();
    }

    return channelStatus.toDetailDto();
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:kakaotalk:' + #applicationId", global = true, eviction = EvictionMode.DROP)
  public void deleteKakaotalkApplication(@NotNull final UUID applicationId) {
    final var application = kakaotalkApplicationService.disable(applicationId);

    resourceSectorService.disable(
        application.productId(),
        ApplicationType.KAKAOTALK,
        SectoredResourceType.APPLICATION,
        application.applicationId());
  }

  @RedisCacheable(key = /*language=SpEL*/ "'application:kakaotalk:' + #updateApplication.applicationId()", returnType = KakaotalkApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public KakaotalkApplicationResult updateKakaotalkApplicationMeta(
      @NotNull final UpdateApplication updateApplication) {
    var updateApplicationMeta = UpdateApplicationMetaDto.builder()
        .name(updateApplication.name())
        .description(updateApplication.description())
        .build();

    final var updatedApplication = kakaotalkApplicationService.updateMeta(
        updateApplication.applicationId(),
        updateApplicationMeta);

    final var storedSectors = applySector(
        updatedApplication.toResource(),
        updatedApplication.sectors());

    return updatedApplication.toBuilder().sectors(storedSectors).build();
  }

  @Transactional
  @RedisCacheable(key = /*language=SpEL*/ "'application:kakaotalk:' + #updateKakaotalkApplicationChannelMeta.applicationId()", returnType = KakaotalkApplicationDetailDto.class, global = true, eviction = EvictionMode.REFRESH)
  public KakaotalkApplicationResult updateKakaotalkApplicationChannel(
      @NotNull UpdateKakaotalkApplicationChannelMeta updateKakaotalkApplicationChannelMeta) {
    var applicationId = updateKakaotalkApplicationChannelMeta.applicationId();
    var channelId = updateKakaotalkApplicationChannelMeta.channelId();
    var adminPhoneNumber = updateKakaotalkApplicationChannelMeta.adminPhoneNumber();
    var categoryCode = updateKakaotalkApplicationChannelMeta.categoryCode();

    var application = kakaotalkApplicationService.updateChannelMeta(
        applicationId,
        channelId,
        adminPhoneNumber,
        categoryCode);

    var request = RegisterSenderProfileRequest.of(channelId, adminPhoneNumber, categoryCode);
    nhnKtbAdminClient.registerSenderProfile(request);
    return application;
  }

  @Transactional
  public KakaotalkApplicationResult authenticateKakaotalkApplication(
      UUID applicationId,
      String token) {
    var application = kakaotalkApplicationService.getFromApplicationId(applicationId);
    var channelId = application.channelId();

    var request = AuthenticateSenderProfileRequest.of(channelId, token);
    var authenticateResponse = nhnKtbAdminClient.authenticateChannel(request);
    return kakaotalkApplicationService.updateChannelSenderKey(
        applicationId,
        authenticateResponse.senderKey());
  }

  public BillingKeyResult registerBillingKeys(
      final UUID productId,
      final String billingKey,
      final String description) {
    return billingKeyService.register(productId, billingKey, description);
  }

  public void deleteBillingKeys(final UUID productId, final List<UUID> billingKeyIds) {
    billingKeyService.delete(productId, billingKeyIds);
  }

  public Slice<? extends BillingKeyResult> getBillingKeys(
      SafeSearchByBillingKeyDto safeSearch) {
    return billingKeyService.getBillingKeys(safeSearch);
  }

  public Slice<? extends BillingKeyPlatformResult> getBillingKeysPlatform(
      SafeSearchByBillingKeyPlatformDto safeSearch) {
    final var usingBillingKeys = smsRecordService.getBillingKeysPlatform(
        safeSearch.productId(),
        safeSearch.from(),
        safeSearch.to(),
        safeSearch.pageRequest());
    final var productIds = usingBillingKeys.stream()
        .filter(item -> item.getBillingKey() != null)
        .map((item) -> UuidUtils.byteArrayToUuid(item.getProductId()))
        .toList();

    final var billingKeys = billingKeyService.getAllBillingKeys(productIds);
    final var billingKeyMap = billingKeys.stream()
        .collect(Collectors.toMap((BillingKeyPlatform::getCspBillingKey), Function.identity()));
    var hasNext = usingBillingKeys.hasNext();

    var content = usingBillingKeys.map(item -> {
          var billingKeyInfo = billingKeyMap.get(item.getCspBillingKey());
          return BillingKeyPlatformDetailDto.builder()
              .id(UuidUtils.byteArrayToUuid(billingKeyInfo.getId()).toString())
              .productId(UuidUtils.byteArrayToUuid(item.getProductId()).toString())
              .productName(billingKeyInfo.getName())
              .billingKey(item.getBillingKey())
              .cspBillingKey(item.getCspBillingKey())
              .description(billingKeyInfo.getDescription())
              .sendType(item.getSendType())
              .build();
        })
        .toList();

    return new SliceImpl<>(content, safeSearch.pageRequest(), hasNext);
  }

  public List<? extends BillingHistory> getBills(
      final Integer year,
      final Integer month) {
    return billingHistoryService.findByMonth(year, month);
  }

  public List<? extends BillingHistory> getBillsByProductId(
      final UUID productId,
      final Integer year,
      final Integer month) {
    return billingHistoryService.findByMonthAndProductId(productId, year, month);
  }

  public List<? extends BillingHistory> getBillsByProductName(
      final String productName,
      final Integer year,
      final Integer month) {
    return billingHistoryService.findByMonthAndProductName(productName, year, month);
  }

  public List<? extends BillingHistory> getBillsByBillingKey(
      final String billingKey,
      final Integer year,
      final Integer month) {
    return billingHistoryService.findByMonthAndBillingKey(billingKey, year, month);
  }

  public void validateBillingKey(UUID productId, String billingKey) {
    if (Objects.isNull(billingKey)) {
      return;
    }

    var findKey = billingKeyService.getBillingKey(productId, billingKey);

    if (findKey.deleted()) {
      var now = ZonedDateTime.now();
      var deletedAt = findKey.deletedAt();
      var yearDifferent = now.getYear() - deletedAt.getYear();
      var monthDifferent = (yearDifferent * 12) + (now.getMonthValue() - deletedAt.getMonthValue());

      if (monthDifferent > 1) {
        throw AdminException.of(
            "BillingKey " + billingKey + " already deleted over 2 month",
            ErrorType.BILLING_KEY_EXCEEDED_DELETION_DATE_ERROR);
      }
    }
  }

  public String createCspBillingKey(UUID productId, String billingKey) {
    if (StringUtils.isBlank(billingKey)) {
      return productId.toString();
    }

    return productId + ":" + billingKey;
  }

  public EmailLocalPartResult registerLocalPart(
      final UUID applicationId,
      final String localPart,
      final String fromName) {
    return emailApplicationService.upsertLocalPart(applicationId, localPart, fromName);
  }

  public EmailLocalPartResult getEmailLocalPart(
      final UUID applicationId,
      final String localPart
  ) {
    return emailApplicationService.getEmailLocalPart(applicationId, localPart);
  }

}
