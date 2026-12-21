package com.hmg.notification.integration.api.sms.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.backends.sms.SmsService;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.sms.enumerate.MessageSizeLimitPolicy;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsRecordStatusType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsTargetType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.dto.sms.model.template.SmsTemplateWithPayloadsResult;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.domain.admin.applications.sms.model.dto.SmsApplicationDetailDto;
import com.hmg.notification.base.domain.admin.product.ProductService;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordDetailDto;
import com.hmg.notification.base.domain.sms.record.model.dto.SmsRecordEntryDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.multipart.MultipartFile;

class SmsApiServiceTest {

  private final AdminService adminService;
  private final SmsService smsService;
  private final SimpleCacheRepository cacheRepository;
  private final ProductService productService;
  private final SmsApiService smsApiService;

  SmsApiServiceTest() {
    this.adminService = Mockito.mock(AdminService.class);
    this.smsService = Mockito.mock(SmsService.class);
    this.cacheRepository = Mockito.mock(SimpleCacheRepository.class);
    this.productService = Mockito.mock(ProductService.class);
    this.smsApiService = new SmsApiService(adminService, smsService, cacheRepository, productService);
  }

  @Test
  void sendSingle_payloads_null_throwsException() {
    var applicationId = UUID.randomUUID();
    var productId = UUID.randomUUID();
    var templateId = UUID.randomUUID().toString();
    var sectors = Set.of("ALL");

    var application = SmsApplicationDetailDto.builder()
        .productId(productId)
        .sectors(sectors)
        .build();
    var template = Mockito.mock(SmsTemplateWithPayloadsResult.class);

    when(adminService.getSmsApplication(applicationId)).thenReturn(application);
    when(smsService.getTemplate(productId, sectors, UUID.fromString(templateId))).thenReturn(template);
    when(template.sectors()).thenReturn(sectors);
    when(template.payloads()).thenReturn(null);

    var exception = Assertions.assertThrows(SmsException.class, () ->
        smsApiService.sendSingle(applicationId, ApplicationRegion.KR, sectors, "01012341234", null, templateId, "billingKey", Map.of(), MessageSizeLimitPolicy.FAILED, null));

    Assertions.assertEquals(ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR, exception.getErrorType());
  }

  @Test
  void sendSingle_withOverrideFiles_passesRawFilesToSmsService_withoutCallingUpload() {
    // given: MMS template, override files provided
    var applicationId = UUID.randomUUID();
    var productId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var region = ApplicationRegion.KR;

    var application = SmsApplicationDetailDto.builder()
        .applicationId(applicationId).productId(productId)
        .sectors(Set.of(PredefinedSector.ALL.name())).build();
    var templatePayload = SmsTemplatePayloadDetailDto.builder()
        .entryId(entryId).payloadId(1).type(SmsType.MMS).archived(false)
        .deliveryType(SmsDeliveryType.GENERAL).build();
    var templateWithPayloads = SmsTemplateWithPayloadsDetailDto.builder()
        .productId(productId).entryId(entryId).name("test-template").enabled(true)
        .sectors(Set.of(PredefinedSector.ALL.name()))
        .payloads(Map.of(1, templatePayload)).build();
    var recordEntry = SmsRecordEntryDetailDto.builder().entryId(entryId).build();
    var record = SmsRecordDetailDto.builder()
        .status(SmsRecordStatusType.REQUEST_SUBMITTED).type(SmsType.MMS).build();
    var file = mock(MultipartFile.class);

    when(adminService.getSmsApplication(applicationId)).thenReturn(application);
    when(smsService.getTemplate(eq(productId), any(), eq(entryId))).thenReturn(templateWithPayloads);
    when(smsService.createRecordEntry(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(recordEntry);
    when(smsService.send(any(), any(), any(), any(), any(), any(), any(), any(), any(), eq(List.of(file))))
        .thenReturn(record);

    // when
    smsApiService.sendSingle(
        applicationId, region, Set.of(PredefinedSector.ALL.name()),
        "01011112222", null, entryId.toString(), null, Map.of(), null,
        List.of(file));

    // then: raw file passed directly, uploadAttachmentForSend NOT called
    verify(smsService).send(any(), any(), any(), any(), any(), any(), any(), any(), any(),
        eq(List.of(file)));
    verify(smsService, Mockito.never()).uploadAttachmentForSend(any(), any(), any());
  }

}