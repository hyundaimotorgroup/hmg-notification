package com.hmg.notification.integration.api.kakaotalk.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.kakaotalk.KakaotalkService;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnTemplateDetail;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.KakaotalkRecordStatusType;
import com.hmg.notification.base.common.dto.kakaotalk.enumerate.TemplateRegistrationStatus;
import com.hmg.notification.base.common.dto.kakaotalk.model.KakaotalkTemplateResult;
import com.hmg.notification.base.common.dto.kakaotalk.model.record.KakaotalkRecordEntryResult;
import com.hmg.notification.base.common.dto.kakaotalk.template.TemplateComment;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.model.dto.KakaotalkApplicationDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.kakaotalk.record.model.dto.KakaotalkRecordDetailDto;
import com.hmg.notification.base.domain.kakaotalk.template.model.dto.KakaotalkTemplateDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.integration.api.kakaotalk.model.communication.template.TemplateResponse;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class KakaotalkApiServiceTest {

  private final AdminService adminService;
  private final KakaotalkService kakaotalkService;
  private final ResourceSectorService resourceSectorService;
  private final SimpleCacheRepository cacheRepository;
  private final ExecutorService executorService;
  private final KakaotalkApiService kakaotalkApiService;

  public KakaotalkApiServiceTest() {
    adminService = mock(AdminService.class);
    kakaotalkService = mock(KakaotalkService.class);
    resourceSectorService = mock(ResourceSectorService.class);
    cacheRepository = mock(SimpleCacheRepository.class);
    executorService = mock(ExecutorService.class);
    kakaotalkApiService = new KakaotalkApiService(
        adminService,
        kakaotalkService,
        resourceSectorService,
        cacheRepository,
        executorService);
  }

  @Test
  void test_getTemplates() {
    // given
    final UUID templateId = UUID.randomUUID();
    final UUID productId = UUID.randomUUID();
    final UUID applicationId = UUID.randomUUID();
    final KakaotalkTemplateResult templateResult = makeTemplateDetailDto(templateId, productId, applicationId, TemplateRegistrationStatus.REJECTED);
    final KakaotalkTemplateResult requestedTemplateResult = makeTemplateDetailDto(templateId, productId, applicationId, TemplateRegistrationStatus.REQUESTED);
    final KakaotalkApplicationResult applicationResult = KakaotalkApplicationDetailDto.builder()
        .productId(productId)
        .channelSenderKey("channelSenderKey")
        .build();
    final var nhnTemplateDetail = NhnTemplateDetail.builder()
        .status(TemplateRegistrationStatus.REJECTED.name())
        .comments(Collections.singletonList(
            TemplateComment.builder()
                .content("comment")
                .build()
        ))
        .build();

    // when
    when(kakaotalkService.getTemplates(productId, PredefinedSector.PRIVILEGED_SECTORS)).thenReturn(
        Arrays.asList(templateResult, requestedTemplateResult));
    when(adminService.getKakaotalkApplication(templateResult.applicationId())).thenReturn(
        applicationResult);
    when(kakaotalkService.getTemplateFromVendor(
        applicationResult.channelSenderKey(),
        requestedTemplateResult.templateCode())).thenReturn(nhnTemplateDetail);

    doAnswer(invocation -> {
      Runnable task = invocation.getArgument(0);
      task.run();
      return null;
    }).when(executorService).execute(any(Runnable.class));

    List<TemplateResponse> response = kakaotalkApiService.getTemplates(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS);

    // then
    Assertions.assertThat(response)
        .usingRecursiveComparison()
        .ignoringFields("buttons", "templateId")
        .isEqualTo(Arrays.asList(templateResult, requestedTemplateResult));

    verify(adminService, times(1)).getKakaotalkApplication(requestedTemplateResult.applicationId());
    verify(
        kakaotalkService,
        times(1)).getTemplateFromVendor(
        applicationResult.channelSenderKey(),
        requestedTemplateResult.templateCode());
    verify(
        kakaotalkService,
        times(1)).updateTemplateRegistrationStatus(
        productId,
        requestedTemplateResult.templateId(),
        TemplateRegistrationStatus.convert(nhnTemplateDetail.status()),
        nhnTemplateDetail.templateContent());

  }

  @Test
  void test_getTemplate() {
    // given
    final UUID productId = UUID.randomUUID();
    final UUID applicationId = UUID.randomUUID();
    final UUID templateId = UUID.randomUUID();
    final KakaotalkTemplateResult templateResult = makeTemplateDetailDto(templateId, productId, applicationId, TemplateRegistrationStatus.APPROVED);

    // when
    when(kakaotalkService.getTemplate(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateId)).thenReturn(templateResult);

    TemplateResponse response = kakaotalkApiService.getTemplate(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateId.toString());

    // then
    verify(adminService, times(0)).getKakaotalkApplication(templateResult.applicationId());

    Assertions.assertThat(response)
        .usingRecursiveComparison()
        .ignoringFields("buttons", "templateId")
        .satisfies(r -> {
          TemplateResponse result = (TemplateResponse) r;
          Assertions.assertThat(UUID.fromString(result.templateId()))
              .isEqualTo(templateResult.templateId());
        })
        .isEqualTo(templateResult);
  }

  @Test
  void test_getTemplate_REJECTED() {
    // given
    final UUID productId = UUID.randomUUID();
    final UUID applicationId = UUID.randomUUID();
    final UUID templateId = UUID.randomUUID();
    final KakaotalkTemplateResult templateResult = makeTemplateDetailDto(templateId, productId, applicationId, TemplateRegistrationStatus.REJECTED);
    final KakaotalkApplicationResult applicationResult = KakaotalkApplicationDetailDto.builder()
        .channelSenderKey("channelSenderKey")
        .build();
    final var nhnTemplateDetail = NhnTemplateDetail.builder()
        .status(TemplateRegistrationStatus.REJECTED.name())
        .comments(Collections.singletonList(
            TemplateComment.builder()
                .content("comment")
                .build()
        ))
        .build();

    // when
    when(kakaotalkService.getTemplate(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateId)).thenReturn(templateResult);
    when(adminService.getKakaotalkApplication(templateResult.applicationId())).thenReturn(
        applicationResult);
    when(kakaotalkService.getTemplateFromVendor(
        applicationResult.channelSenderKey(),
        templateResult.templateCode())).thenReturn(nhnTemplateDetail);

    TemplateResponse response = kakaotalkApiService.getTemplate(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateId.toString());

    // then
    verify(adminService, times(1)).getKakaotalkApplication(templateResult.applicationId());
    verify(
        kakaotalkService,
        times(1)).getTemplateFromVendor(
        applicationResult.channelSenderKey(),
        templateResult.templateCode());

    Assertions.assertThat(response)
        .usingRecursiveComparison()
        .ignoringFields("buttons", "templateId", "comments")
        .satisfies(r -> {
          TemplateResponse result = (TemplateResponse) r;
          Assertions.assertThat(UUID.fromString(result.templateId()))
              .isEqualTo(templateResult.templateId());
          Assertions.assertThat(result.comments())
              .usingRecursiveComparison()
              .isEqualTo(nhnTemplateDetail.comments());
        })
        .isEqualTo(templateResult);
  }

  @Test
  void test_getTemplate_UNDER_INSPECTION() {
    // given
    final UUID productId = UUID.randomUUID();
    final UUID applicationId = UUID.randomUUID();
    final UUID templateId = UUID.randomUUID();
    final KakaotalkTemplateResult templateResult = makeTemplateDetailDto(templateId, productId, applicationId, TemplateRegistrationStatus.UNDER_INSPECTION);
    final KakaotalkApplicationResult applicationResult = KakaotalkApplicationDetailDto.builder()
        .productId(productId)
        .channelSenderKey("channelSenderKey")
        .build();
    final var nhnTemplateDetail = NhnTemplateDetail.builder()
        .status("TSC03")
        .comments(Collections.emptyList())
        .build();

    // when
    when(kakaotalkService.getTemplate(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateId)).thenReturn(templateResult);
    when(adminService.getKakaotalkApplication(templateResult.applicationId())).thenReturn(
        applicationResult);
    when(kakaotalkService.getTemplateFromVendor(
        applicationResult.channelSenderKey(),
        templateResult.templateCode())).thenReturn(nhnTemplateDetail);
    doNothing().when(kakaotalkService)
        .updateTemplateRegistrationStatus(productId, templateId, TemplateRegistrationStatus.APPROVED, nhnTemplateDetail.templateContent());
    doAnswer(invocation -> {
      Runnable task = invocation.getArgument(0);
      task.run();
      return null;
    }).when(executorService).execute(any(Runnable.class));

    TemplateResponse response = kakaotalkApiService.getTemplate(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateId.toString());

    // then
    verify(
        kakaotalkService,
        times(1)).getTemplateFromVendor(
        applicationResult.channelSenderKey(),
        templateResult.templateCode());
    verify(kakaotalkService, times(1))
        .updateTemplateRegistrationStatus(productId, templateId, TemplateRegistrationStatus.APPROVED, nhnTemplateDetail.templateContent());
  }

  @Test
  void test_deleteTemplate() {
    // given
    final var sectors = PredefinedSector.PRIVILEGED_SECTORS;
    final UUID productId = UUID.randomUUID();
    final UUID applicationId = UUID.randomUUID();
    final UUID templateId = UUID.randomUUID();
    final String channelSenderKey = "test-channel-sender-key";
    final KakaotalkApplicationResult applicationResult = KakaotalkApplicationDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .channelSenderKey(channelSenderKey)
        .build();
    final KakaotalkTemplateResult templateResult = makeTemplateDetailDto(templateId, productId, applicationId, TemplateRegistrationStatus.REJECTED);

    // when
    when(kakaotalkService.getTemplate(productId, sectors, templateId)).thenReturn(templateResult);
    when(adminService.getKakaotalkApplication(applicationId)).thenReturn(applicationResult);

    kakaotalkApiService.deleteTemplate(productId, sectors, templateId.toString());

    // then
    verify(adminService, times(1)).getKakaotalkApplication(applicationId);
    verify(kakaotalkService, times(1)).deleteTemplate(
        productId,
        channelSenderKey,
        templateId);
    verify(resourceSectorService, times(1)).disable(
        productId,
        com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType.KAKAOTALK,
        com.hmg.notification.base.common.api.enumerate.SectoredResourceType.TEMPLATE,
        templateId);
  }

  @Test
  void test_sendSingle_validatesBillingKey() {
    // given
    final UUID productId = UUID.randomUUID();
    final UUID applicationId = UUID.randomUUID();
    final Set<String> sectors = PredefinedSector.PRIVILEGED_SECTORS;
    final String receiverNumber = "01012341234";
    final String billingKey = "billing-key-01";
    final String templateId = UUID.randomUUID().toString();
    final Map<String, String> parameters = Collections.emptyMap();

    final KakaotalkApplicationResult application = KakaotalkApplicationDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .channelSenderKey("channelSenderKey")
        .sectors(Set.of(PredefinedSector.ALL.name()))
        .build();

    final KakaotalkRecordEntryResult recordEntry = mock(KakaotalkRecordEntryResult.class);
    when(recordEntry.entryId()).thenReturn(UUID.randomUUID());

    // when
    when(adminService.getKakaotalkApplication(applicationId)).thenReturn(application);
    when(kakaotalkService.createRecordEntry(applicationId, productId, SendType.SINGLE)).thenReturn(recordEntry);
    when(kakaotalkService.send(
        eq(applicationId),
        eq(productId),
        eq("channelSenderKey"),
        eq(recordEntry),
        eq(receiverNumber),
        eq(billingKey),
        eq(UUID.fromString(templateId)),
        eq(parameters),
        eq(sectors))).thenReturn(KakaotalkRecordDetailDto.builder()
        .status(KakaotalkRecordStatusType.REQUEST_SUBMITTED)
        .build());

    kakaotalkApiService.sendSingle(productId, applicationId, sectors, receiverNumber, billingKey, templateId, parameters);

    // then
    verify(adminService, times(1)).validateBillingKey(productId, billingKey);
    verify(kakaotalkService, times(1)).send(
        eq(applicationId),
        eq(productId),
        eq("channelSenderKey"),
        eq(recordEntry),
        eq(receiverNumber),
        eq(billingKey),
        eq(UUID.fromString(templateId)),
        eq(parameters),
        eq(sectors));
  }

  private KakaotalkTemplateDetailDto makeTemplateDetailDto(
      UUID templateId,
      UUID productId,
      UUID applicationId,
      TemplateRegistrationStatus registrationStatus) {
    return KakaotalkTemplateDetailDto.simple(
        templateId,
        applicationId,
        productId,
        "name",
        "templateCode",
        "channelId",
        registrationStatus,
        null,
        null
    );
  }

}