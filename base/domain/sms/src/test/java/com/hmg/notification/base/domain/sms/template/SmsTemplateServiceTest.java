package com.hmg.notification.base.domain.sms.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.sms.enumerate.SmsDeliveryType;
import com.hmg.notification.base.common.dto.sms.enumerate.SmsType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.SmsException;
import com.hmg.notification.base.domain.sms.sector.SmsResourceSectorEntity;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementOptOutSettingEntity;
import com.hmg.notification.base.domain.sms.setting.advertisement.SmsAdvertisementOptOutSettingRepository;
import com.hmg.notification.base.domain.sms.setting.advertisement.model.dto.SmsAdvertisementOptOutSettingDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.CreateSmsTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.SmsTemplateWithPayloadsDetailDto;
import com.hmg.notification.base.domain.sms.template.model.dto.UpdateSmsTemplateEntryMetaDto;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.commons.lang3.stream.Streams;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class SmsTemplateServiceTest {

  private final SmsTemplateEntryRepository entryRepository;
  private final SmsTemplatePayloadRepository payloadRepository;
  private final SmsTemplatePayloadWithEntryRepository payloadWithEntryRepository;
  private final SmsTemplateEntryWithPayloadRepository entryWithPayloadRepository;
  private final SmsPayloadAttachmentRepository payloadAttachmentRepository;
  private final SmsAdvertisementOptOutSettingRepository optOutSettingRepository;
  private final SmsTemplateService smsTemplateService;

  public SmsTemplateServiceTest() {
    entryRepository = mock(SmsTemplateEntryRepository.class);
    payloadRepository = mock(SmsTemplatePayloadRepository.class);
    entryWithPayloadRepository = mock(SmsTemplateEntryWithPayloadRepository.class);
    payloadWithEntryRepository = mock(SmsTemplatePayloadWithEntryRepository.class);
    payloadAttachmentRepository = mock(SmsPayloadAttachmentRepository.class);
    optOutSettingRepository = mock(SmsAdvertisementOptOutSettingRepository.class);

    smsTemplateService = new SmsTemplateService(
        entryRepository,
        payloadRepository,
        payloadWithEntryRepository,
        entryWithPayloadRepository,
        payloadAttachmentRepository,
        optOutSettingRepository);
  }

  @Test
  void updateTemplateEntryMetaTest_Success_AllFields() {
    // given
    var productId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var name = "test-name";
    var description = "test-description";
    var entity = new SmsTemplateEntryEntity();
    entity.setProductId(productId);
    entity.setId(templateId);
    entity.setName(name);
    entity.setDescription(description);
    var changedName = "changed-test-name";
    var changedDescription = "changed-test-description";
    var updateDto = UpdateSmsTemplateEntryMetaDto.builder()
        .entryId(templateId)
        .productId(productId)
        .name(changedName)
        .description(changedDescription)
        .build();
    var updatedEntity = new SmsTemplateEntryEntity();
    updatedEntity.setProductId(productId);
    updatedEntity.setId(templateId);
    updatedEntity.setName(changedName);
    updatedEntity.setDescription(changedDescription);

    when(entryRepository.findByIdAndProductIdAndEnabled(eq(templateId), eq(productId), eq(true)))
        .thenReturn(entity);
    when(entryRepository.save(eq(updatedEntity)))
        .thenReturn(updatedEntity);

    // when
    var result = smsTemplateService.updateTemplateEntryMeta(updateDto);

    // then
    assertEquals(changedName, result.name());
    assertEquals(changedDescription, result.description());
  }

  @Test
  void createPayloadTest_Success_General() {
    // given
    var productId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var now = ZonedDateTime.now();
    var createTemplatePayload = CreateSmsTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS)
        .deliveryType(SmsDeliveryType.GENERAL)
        .build();
    var candidateEntity = SmsTemplatePayloadEntity.builder()
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS.name())
        .deliveryType(SmsDeliveryType.GENERAL)
        .archived(false)
        .build();
    var savedEntity = SmsTemplatePayloadEntity.builder()
        .id(1234)
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS.name())
        .deliveryType(SmsDeliveryType.GENERAL)
        .archived(false)
        .attachments(Set.of())
        .createdAt(now)
        .createdBy("UNKNOWN")
        .updatedAt(now)
        .updatedBy("UNKNOWN")
        .build();
    var expected = SmsTemplatePayloadDetailDto.builder()
        .payloadId(1234)
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS)
        .deliveryType(SmsDeliveryType.GENERAL)
        .archived(false)
        .attachments(List.of())
        .createdAt(now)
        .createdBy("UNKNOWN")
        .build();
    when(payloadRepository.findByEntryIdAndProductIdAndArchived(eq(templateId), eq(productId), eq(false)))
        .thenReturn(null);
    when(payloadRepository.save(eq(candidateEntity)))
        .thenReturn(savedEntity);

    // when
    var actual = smsTemplateService.createPayload(createTemplatePayload);

    // then
    assertEquals(expected, actual);
  }

  @Test
  void createPayloadTest_Success_Advertisement() {
    // given
    var productId = UUID.randomUUID();
    var templateId = UUID.randomUUID();
    var now = ZonedDateTime.now();
    var createTemplatePayload = CreateSmsTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS)
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .advertisementOptOutSettingId(5678L)
        .build();
    var optOutSetting = SmsAdvertisementOptOutSettingEntity.builder()
        .id(5678L)
        .productId(productId)
        .advertisementSettingId(9012L)
        .createdAt(now)
        .createdBy("UNKNOWN")
        .updatedAt(now)
        .updatedBy("UNKNOWN")
        .build();
    var candidateEntity = SmsTemplatePayloadEntity.builder()
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS.name())
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .optOutSetting(optOutSetting)
        .archived(false)
        .build();
    var savedEntity = SmsTemplatePayloadEntity.builder()
        .id(1234)
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS.name())
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .optOutSetting(optOutSetting)
        .archived(false)
        .attachments(Set.of())
        .createdAt(now)
        .createdBy("UNKNOWN")
        .updatedAt(now)
        .updatedBy("UNKNOWN")
        .build();
    var optOutSettingDto = SmsAdvertisementOptOutSettingDetailDto.builder()
        .advertisementOptOutSettingId(5678L)
        .productId(productId)
        .advertisementSettingId(9012L)
        .createdAt(now)
        .createdBy("UNKNOWN")
        .updatedAt(now)
        .updatedBy("UNKNOWN")
        .build();
    var expected = SmsTemplatePayloadDetailDto.builder()
        .payloadId(1234)
        .productId(productId)
        .entryId(templateId)
        .title("test title")
        .body("test body")
        .type(SmsType.LMS)
        .deliveryType(SmsDeliveryType.ADVERTISEMENT)
        .optOutSetting(optOutSettingDto)
        .archived(false)
        .attachments(List.of())
        .createdAt(now)
        .createdBy("UNKNOWN")
        .build();
    when(payloadRepository.findByEntryIdAndProductIdAndArchived(eq(templateId), eq(productId), eq(false)))
        .thenReturn(null);
    when(optOutSettingRepository.findByIdAndProductId(eq(5678L), eq(productId))).thenReturn(optOutSetting);
    when(payloadRepository.save(eq(candidateEntity)))
        .thenReturn(savedEntity);

    // when
    var actual = smsTemplateService.createPayload(createTemplatePayload);

    // then
    assertEquals(expected, actual);
  }

  @Test
  void toDetailDto_template() {
    final SmsTemplateEntryWithPayloadEntity entity = SmsTemplateEntryWithPayloadEntity.builder()
        .productId(UUID.randomUUID())
        .id(UUID.randomUUID())
        .name("name")
        .description("description")
        .enabled(true)
        .createdAt(ZonedDateTime.now())
        .createdBy("TEST")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("TEST")
        .payloads(
            Collections.singletonList(
                SmsTemplatePayloadEntity.builder()
                    .id(1)
                    .build()
            )
        )
        .sectors(Set.of(
            SmsResourceSectorEntity.builder()
                .name("ALL")
                .build()
        ))
        .build();

    final SmsTemplateWithPayloadsDetailDto smsTemplateDetail = SmsTemplateService.toDetailDto(entity);

    Assertions.assertThat(smsTemplateDetail)
        .usingRecursiveComparison()
        .ignoringFields("entryId", "payloads", "sectors")
        .satisfies(it -> {
          SmsTemplateWithPayloadsDetailDto detailDto = (SmsTemplateWithPayloadsDetailDto) it;
          Assertions.assertThat(detailDto.sectors()).isEqualTo(Streams.of(entity.getSectors()).map(SmsResourceSectorEntity::getName).collect(Collectors.toSet()));
        })
        .isEqualTo(entity);
  }

  @Test
  void getWithPayloads_not_exist() {
    final var productId = UUID.randomUUID();
    final var entryId = UUID.randomUUID();
    final var templatePayloadSafeSearch = SafeSearchTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();

    when(entryWithPayloadRepository.findByAndProductIdEntryIdAndEnabledAndPayload_Archived(any(), any(), any(), any())).thenReturn(null);

    var exception = Assertions.catchThrowableOfType(SmsException.class, () -> smsTemplateService.getWithPayloads(templatePayloadSafeSearch));

    assertEquals(ErrorType.SMS_TEMPLATE_PAYLOAD_WITH_ENTRY_LOAD_ERROR, exception.getErrorType());
  }


}
