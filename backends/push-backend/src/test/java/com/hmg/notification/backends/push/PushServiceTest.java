package com.hmg.notification.backends.push;

import static com.hmg.notification.base.common.utils.LambdaUtils.consume;
import static com.hmg.notification.base.common.utils.LambdaUtils.function;
import static com.hmg.notification.base.common.utils.LambdaUtils.tuples;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import com.hmg.notification.backends.push.model.dto.AwsPublishResultDto;
import com.hmg.notification.backends.push.model.dto.PushRecordEntryResultDto;
import com.hmg.notification.backends.push.model.dto.PushTemplatePayloadMock;
import com.hmg.notification.backends.push.model.dto.RegisterDeviceMock;
import com.hmg.notification.backends.push.model.dto.UpdateDeviceMock;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.api.enumerate.SectoredResourceType;
import com.hmg.notification.base.common.constant.OrderBy;
import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.common.dto.push.enumerate.PushMessageMode;
import com.hmg.notification.base.common.dto.push.enumerate.PushRecordStatusType;
import com.hmg.notification.base.common.dto.push.enumerate.SendMode;
import com.hmg.notification.base.common.dto.push.model.device.PushDeviceWithAliasesResult;
import com.hmg.notification.base.common.utils.LambdaUtils;
import com.hmg.notification.base.domain.admin.applications.push.model.dto.PushApplicationDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.push.device.PushDeviceService;
import com.hmg.notification.base.domain.push.device.model.dto.CreatePushDeviceDto;
import com.hmg.notification.base.domain.push.device.model.dto.PushDeviceDetailDto;
import com.hmg.notification.base.domain.push.device.model.dto.PushDeviceWithAliasDetailDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByApplicationIdDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdAndAliasDto;
import com.hmg.notification.base.domain.push.device.model.dto.SafeSearchByDeviceIdDto;
import com.hmg.notification.base.domain.push.device.model.dto.UpdateDeviceDto;
import com.hmg.notification.base.domain.push.record.PushRecordService;
import com.hmg.notification.base.domain.push.record.model.dto.CountUnreadPushRecordsDto;
import com.hmg.notification.base.domain.push.record.model.dto.CreatePushRecordEntryDto;
import com.hmg.notification.base.domain.push.record.model.dto.InsertRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordEntryDetailDto;
import com.hmg.notification.base.domain.push.record.model.dto.PushRecordHistoryDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordByIdDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordPageByEntryDto;
import com.hmg.notification.base.domain.push.template.PushTemplateService;
import com.hmg.notification.base.domain.push.template.model.dto.CreatePushTemplateDto;
import com.hmg.notification.base.domain.push.template.model.dto.CreatePushTemplatePayloadDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplateEntryDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.PushTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplateEntryIdsDto;
import com.hmg.notification.base.domain.push.template.model.dto.SafeSearchTemplatePayloadDto;
import com.hmg.notification.base.domain.push.template.model.dto.UpdatePushTemplateEntryMetaDto;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.StreamUtils;

public class PushServiceTest {

  private final AwsPushClient awsPushClient;
  private final PushDeviceService pushDeviceService;
  private final PushRecordService pushRecordService;
  private final PushTemplateService pushTemplateService;
  private final ResourceSectorService resourceSectorService;
  private final SimpleCacheRepository simpleCacheRepository;
  private final PushService pushService;

  private static final String DEFAULT_CSP_PAYER = null;

  public PushServiceTest() {
    awsPushClient = mock(AwsPushClient.class);
    pushDeviceService = mock(PushDeviceService.class);
    pushRecordService = mock(PushRecordService.class);
    pushTemplateService = mock(PushTemplateService.class);
    resourceSectorService = mock(ResourceSectorService.class);
    simpleCacheRepository = mock(SimpleCacheRepository.class);

    pushService = new PushService(
        awsPushClient,
        pushDeviceService,
        pushRecordService,
        pushTemplateService,
        resourceSectorService,
        simpleCacheRepository);
  }

  @Test
  @DisplayName("Register iOS device; success")
  public void registerDevice_Success_Ios() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var application =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .enabled(true)
            .apnsAwsPlatformApplicationArn("testApnsPlatformArn")
            .build();
    final var registerDevice =
        RegisterDeviceMock.builder()
            .token("testToken")
            .platform(PlatformType.IOS)
            .locale("kr")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    final var device =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .token("testToken")
            .platform(PlatformType.IOS)
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    final var createPushDevice =
        CreatePushDeviceDto.builder()
            .token("testToken")
            .applicationId(applicationId)
            .model("iphone")
            .platform(PlatformType.IOS)
            .deviceUuid("testDeviceUuid")
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .build();
    when(awsPushClient.registerPushToken(eq("testToken"), eq("testApnsPlatformArn")))
        .thenReturn("testEndpointArn");
    when(pushDeviceService.saveDevice(eq(createPushDevice))).thenReturn(device);

    // when
    final var actual = pushService.registerDevice(application, registerDevice);

    // then
    final var expected =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .token("testToken")
            .platform(PlatformType.IOS)
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    assertEquals(expected, actual);
    verify(awsPushClient, times(1)).registerPushToken(any(), any());
    verify(pushDeviceService, times(1)).saveDevice(any(CreatePushDeviceDto.class));
  }

  @Test
  @DisplayName("Register Android device; success")
  public void registerDeviceTest_Success_Android() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var application =
        PushApplicationDetailDto.builder()
            .applicationId(applicationId)
            .enabled(true)
            .gcmAwsPlatformApplicationArn("testGcmPlatformArn")
            .build();
    final var registerDevice =
        RegisterDeviceMock.builder()
            .token("testToken")
            .platform(PlatformType.ANDROID)
            .locale("kr")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    final var device =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .token("testToken")
            .platform(PlatformType.ANDROID)
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    final var createPushDevice =
        CreatePushDeviceDto.builder()
            .token("testToken")
            .applicationId(applicationId)
            .model("iphone")
            .platform(PlatformType.ANDROID)
            .deviceUuid("testDeviceUuid")
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .build();
    when(awsPushClient.registerPushToken(eq("testToken"), eq("testGcmPlatformArn")))
        .thenReturn("testEndpointArn");
    when(pushDeviceService.saveDevice(eq(createPushDevice))).thenReturn(device);

    // when
    final var actual = pushService.registerDevice(application, registerDevice);

    // then
    final var expected =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .token("testToken")
            .platform(PlatformType.ANDROID)
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    assertEquals(expected, actual);
    verify(awsPushClient, times(1)).registerPushToken(any(), any());
    verify(pushDeviceService, times(1)).saveDevice(any(CreatePushDeviceDto.class));
  }

  @Test
  @DisplayName("Register device; aws token registration failed")
  public void registerPushTokenTest_Failure_AwsUTokenRegistrationFailed() {
    // given
    final var application =
        PushApplicationDetailDto.builder()
            .applicationId(UUID.randomUUID())
            .apnsAwsPlatformApplicationArn("testPlatformArn")
            .build();
    final var registerDevice =
        RegisterDeviceMock.builder()
            .token("testUnavailableToken")
            .platform(PlatformType.IOS)
            .locale("kr")
            .model("iphone")
            .deviceUuid("testDeviceUuid")
            .build();
    when(awsPushClient.registerPushToken(any(), any()))
        .thenThrow(AwsException.of("AWS unavailable", ErrorType.AWS_SNS_CLIENT_ERROR));
    lenient()
        .when(pushDeviceService.saveDevice(any(CreatePushDeviceDto.class)))
        .thenThrow(new UnsupportedOperationException());

    // when
    final var actual = (Executable) () -> pushService.registerDevice(application, registerDevice);

    // then
    assertThrowsExactly(AwsException.class, actual);
    verify(awsPushClient, times(1)).registerPushToken(any(), any());
    verify(pushDeviceService, never()).saveDevice(any(CreatePushDeviceDto.class));
  }

  @Test
  @DisplayName("Update device; success")
  public void updateDevice_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var updateDevice =
        UpdateDeviceMock.builder()
            .deviceId(deviceId)
            .locale("kr")
            .osVersion("testOsVersion")
            .appVersion("testAppVersion")
            .build();
    final var updatePushDevice =
        UpdateDeviceDto.builder()
            .locale("kr")
            .osVersion("testOsVersion")
            .appVersion("testAppVersion")
            .build();
    final var pushDevice =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .applicationId(applicationId)
            .token("testToken")
            .locale("kr")
            .osVersion("testOsVersion")
            .appVersion("testAppVersion")
            .build();
    when(pushDeviceService.saveDevice(eq(applicationId), eq(deviceId), eq(updatePushDevice)))
        .thenReturn(pushDevice);

    // when
    final var actual = pushService.updateDevice(applicationId, updateDevice);

    // then
    final var expected =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .applicationId(applicationId)
            .token("testToken")
            .locale("kr")
            .appVersion("testAppVersion")
            .osVersion("testOsVersion")
            .build();
    assertEquals(expected, actual);
    verify(pushDeviceService, times(1)).saveDevice(any(), any(), any());
  }

  @Test
  @DisplayName("Delete device; success")
  public void deleteDeviceTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var safeSearch =
        SafeSearchByDeviceIdDto.builder().applicationId(applicationId).deviceId(deviceId).build();
    final var device =
        PushDeviceDetailDto.builder()
            .deviceId(deviceId)
            .applicationId(applicationId)
            .token("testToken")
            .build();
    final var application = PushApplicationDetailDto.builder()
        .applicationId(applicationId)
        .build();

    when(pushDeviceService.deleteDevice(eq(safeSearch))).thenReturn(device);

    // when
    pushService.deleteDevice(application, deviceId);

    //
    verify(pushDeviceService, times(1)).deleteDevice(any());
    verify(awsPushClient, times(1)).deletePushToken(any());
  }

  @Test
  @DisplayName("Get devices related to alias; success")
  public void getDevicesOfUserTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceIds = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    final var application = PushApplicationDetailDto.builder().applicationId(applicationId).build();
    final var safeSearch =
        SafeSearchByAliasDto.builder().applicationId(applicationId).alias("testUserId").build();
    final var devices =
        deviceIds.stream()
            .map(
                deviceId ->
                    PushDeviceDetailDto.builder()
                        .token("testToken; " + deviceId)
                        .deviceId(deviceId)
                        .build())
            .toList();
    when(pushDeviceService.getDeviceOfAlias(eq(safeSearch))).thenReturn(devices);

    // when
    final var actual = pushService.getDevicesOfAlias(application.applicationId(), "testUserId");

    // then
    final var expected =
        deviceIds.stream()
            .map(
                deviceId ->
                    PushDeviceDetailDto.builder()
                        .deviceId(deviceId)
                        .token("testToken; " + deviceId)
                        .build())
            .toList();
    assertEquals(expected, actual);
    verify(pushDeviceService, times(1)).getDeviceOfAlias(any());
  }

  @Test
  @DisplayName("Unmap alias using a deviceId; success")
  public void unmapByDeviceTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();

    // when
    pushService.unmapByDevice(applicationId, deviceId);

    // then
    verify(pushDeviceService, times(1))
        .deleteMapping(any(SafeSearchByDeviceIdDto.class));
  }

  @Test
  @DisplayName("Unmap alias using an alias; success")
  public void unmapByAliasTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var alias = "testAlias";

    // when
    pushService.unmapByAlias(applicationId, alias);

    // then
    verify(pushDeviceService, times(1))
        .deleteMapping(any(SafeSearchByAliasDto.class));
  }

  @Test
  @DisplayName("Unmap alias using a device and an alias; success")
  public void unmapByDeviceIdAndAliasTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var alias = "testAlias";

    // when
    pushService.unmapByDeviceAndAlias(applicationId, deviceId, alias);

    // then
    verify(pushDeviceService, times(1))
        .deleteMapping(any(SafeSearchByDeviceIdAndAliasDto.class));
  }

  @Test
  @DisplayName("Create record entry; success")
  public void createRecordEntryTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var entryId = UUID.randomUUID();
    final var application = PushApplicationDetailDto.builder().applicationId(applicationId).build();
    final var createRecordEntry =
        CreatePushRecordEntryDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .sendType(SendType.SINGLE)
            .build();
    final var recordEntry =
        PushRecordEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(entryId)
            .build();
    when(pushRecordService.createRecordEntry(eq(createRecordEntry))).thenReturn(recordEntry);

    // when
    final var actual = pushService.createRecordEntry(productId, application, SendType.SINGLE, null, null);

    // then
    final var expected =
        PushRecordEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(entryId)
            .build();
    assertEquals(expected, actual);
    verify(pushRecordService, times(1)).createRecordEntry(any());
  }

  @Test
  @DisplayName("Publish push message using templateId and deviceId; success")
  public void publishTest_Success_TemplateId() {
    // given
    final var applicationId = UUID.randomUUID();
    final var recordEntryId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var application = PushApplicationDetailDto.builder().applicationId(applicationId).build();
    final var searchDevice =
        SafeSearchByDeviceIdDto.builder().applicationId(applicationId).deviceId(deviceId).build();
    final var device =
        PushDeviceDetailDto.builder()
            .applicationId(applicationId)
            .deviceId(deviceId)
            .locale("kr")
            .awsEndpointArn("testEndpointArn")
            .token("testToken")
            .platform(PlatformType.IOS)
            .build();
    final var payload = PushTemplatePayloadDetailDto.builder().payloadId(1234).build();
    final var defaultPayload = PushTemplatePayloadDetailDto.builder().payloadId(9012).build();
    final var insertRecord =
        InsertRecordDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .payloadId(1234)
            .deviceId(deviceId)
            .platform(PlatformType.IOS)
            .templateName("test-push-template-name")
            .token("testToken")
            .locale("kr")
            .methodKey(PushMessageMode.DEVICE_BY_TEMPLATE.name())
            .status(PushRecordStatusType.REQUEST_ACCEPTED)
            .tags(Set.of())
            .build();
    final var insertedRecord =
        PushRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .payloadId(1234)
            .recordId(5678)
            .payload("test payload")
            .deviceId(deviceId)
            .platform(PlatformType.IOS)
            .alias("testUserId")
            .token("testToken")
            .methodKey(PushMessageMode.DEVICE_BY_TEMPLATE.name())
            .status(PushRecordStatusType.REQUEST_ACCEPTED)
            .tags(Set.of())
            .build();
    final var searchRecord =
        SafeSearchRecordByIdDto.builder().applicationId(applicationId).recordId(5678).build();
    final var awsPublishResult =
        AwsPublishResultDto.builder().msgId("testMsgId").payload("test payload").build();
    final var updatedRecord =
        PushRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .recordId(5678)
            .payload("test payload")
            .deviceId(deviceId)
            .platform(PlatformType.IOS)
            .awsMessageId("testMsgId")
            .alias("testUserId")
            .token("testToken")
            .locale("kr")
            .templateName("test-push-template-name")
            .methodKey(PushMessageMode.DEVICE_BY_TEMPLATE.name())
            .status(PushRecordStatusType.REQUEST_ACCEPTED)
            .tags(Set.of())
            .build();
    final var submittedRecord =
        PushRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .recordId(5678)
            .payload("test payload")
            .deviceId(deviceId)
            .platform(PlatformType.IOS)
            .awsMessageId("testMsgId")
            .alias("testUserId")
            .token("testToken")
            .locale("kr")
            .templateName("test-push-template-name")
            .methodKey(PushMessageMode.DEVICE_BY_TEMPLATE.name())
            .status(PushRecordStatusType.REQUEST_SUBMITTED)
            .tags(Set.of())
            .build();
    when(pushDeviceService.getDevice(eq(searchDevice))).thenReturn(device);
    when(awsPushClient.publish(
        eq(null), eq(null), eq(null), eq("testEndpointArn"),
        eq(SendMode.SEND_AND_HISTORY))).thenReturn(
        awsPublishResult);
    when(pushRecordService.insertRecord(any())).thenReturn(insertedRecord);
    when(pushRecordService.updateRecordStatusAsRequestSubmitted(
        eq(searchRecord), eq("testMsgId"), eq("test payload")))
        .thenReturn(updatedRecord);
    when(pushRecordService.insertHistory(eq(updatedRecord)))
        .thenReturn(submittedRecord);

    // when
    final var actual =
        pushService.publish(
            application,
            recordEntryId,
            System.currentTimeMillis(),
            0L,
            deviceId,
            null,
            PushMessageMode.DEVICE_BY_TEMPLATE.name(),
            Set.of(),
            SendMode.SEND_AND_HISTORY,
            defaultPayload,
            "test-push-template-name",
            Map.of("kr", payload),
            null);

    // then
    final var expected =
        PushRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .recordId(5678)
            .payload("test payload")
            .deviceId(deviceId)
            .alias("testUserId")
            .token("testToken")
            .platform(PlatformType.IOS)
            .locale("kr")
            .awsMessageId("testMsgId")
            .templateName("test-push-template-name")
            .methodKey(PushMessageMode.DEVICE_BY_TEMPLATE.name())
            .status(PushRecordStatusType.REQUEST_SUBMITTED)
            .tags(Set.of())
            .build();
    assertEquals(expected, actual);
    verify(pushDeviceService, times(1)).getDevice(any(SafeSearchByDeviceIdDto.class));
    verify(awsPushClient, times(1)).publish(any(), any(), any(), any(), any());
    verify(pushRecordService, times(1)).insertRecord(any());
    verify(pushRecordService, times(1)).updateRecordStatusAsRequestSubmitted(any(), any(), any());
  }

  @Test
  @DisplayName("Count unread records of deviceId; success")
  public void countUnreadRecordsTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var now = ZonedDateTime.now();
    final var countUnreadRecord =
        CountUnreadPushRecordsDto.builder()
            .applicationId(applicationId)
            .deviceId(deviceId)
            .from(now.minusMinutes(3))
            .to(now)
            .build();
    when(pushRecordService.countUnreadRecord(countUnreadRecord)).thenReturn(3L);

    // when
    final var actual = pushService.countUnreadRecords(
        applicationId,
        deviceId,
        now.minusMinutes(3),
        now);

    // then
    assertEquals(3L, actual);
    verify(pushRecordService, times(1)).countUnreadRecord(any());
  }

  @Test
  @DisplayName("Get page of record entries; success")
  public void getRecordEntriesTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var entryIds = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    final var now = ZonedDateTime.now();
    final var entries =
        entryIds.stream()
            .map(
                entryId ->
                    PushRecordEntryDetailDto.builder()
                        .entryId(entryId)
                        .applicationId(applicationId)
                        .build())
            .toList();
    final var pageable = PageRequest.of(0, 10, Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN)));
    final var entryPage = new PageImpl<>(entries, pageable, 3L);
    when(pushRecordService.getRecordEntries(
        eq(applicationId),
        eq(now.minusMonths(1)),
        eq(now),
        eq(pageable))).thenReturn(entryPage);

    // when
    final var actual = pushService.getRecordEntries(applicationId, now.minusMonths(1), now, 0, 10);

    // then
    final var results =
        entryIds.stream()
            .map(
                entryId ->
                    PushRecordEntryResultDto.builder()
                        .entryId(entryId)
                        .applicationId(applicationId)
                        .build())
            .toList();
    final var expected =
        new PageImpl<>(results, PageRequest.of(0, 10, Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN))), 3L);
    assertEquals(expected, actual);
    verify(pushRecordService, times(1)).getRecordEntries(any(), any(), any(), any());
  }

  @Test
  @DisplayName("Get records of record entry; success")
  public void getRecordOfEntryTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var recordEntryId = UUID.randomUUID();
    final var now = ZonedDateTime.now();
    final var record_payload_device_ids =
        List.of(
            tuples(1, 5, UUID.randomUUID()),
            tuples(2, 6, UUID.randomUUID()),
            tuples(3, 7, UUID.randomUUID()),
            tuples(4, 8, UUID.randomUUID()));
    final var pageable = PageRequest.of(0, 10, Sort.by(Sort.Order.desc(OrderBy.RECORD_ENTRIES_ORDER_BY_COLUMN)));
    final var searchRecord =
        SafeSearchRecordPageByEntryDto.builder()
            .applicationId(applicationId)
            .recordEntryId(recordEntryId)
            .from(now.minusMonths(1))
            .to(now)
            .pageRequest(pageable)
            .build();
    final var records =
        record_payload_device_ids.stream()
            .map(
                function(
                    (recordId, payloadId, deviceId) ->
                        PushRecordDetailDto.builder()
                            .entryId(recordEntryId)
                            .applicationId(applicationId)
                            .payload("test payload")
                            .recordId(recordId)
                            .deviceId(deviceId)
                            .build()))
            .toList();
    final var recordPage = new PageImpl<>(records, pageable, 4L);
    when(pushRecordService.getRecordsByEntry(eq(searchRecord), eq(Set.of("ALL")))).thenReturn(recordPage);

    // when
    final var actual = pushService.getRecordsOfEntry(
        applicationId,
        recordEntryId,
        now.minusMonths(1),
        now,
        null,
        0,
        10,
        Set.of("ALL")
        );

    // then
    final var expectedList =
        record_payload_device_ids.stream()
            .map(
                function(
                    (recordId, payloadId, deviceId) ->
                        PushRecordDetailDto.builder()
                            .entryId(recordEntryId)
                            .applicationId(applicationId)
                            .payload("test payload")
                            .recordId(recordId)
                            .deviceId(deviceId)
                            .build()))
            .toList();
    final var expected = new PageImpl<>(expectedList, pageable, 4L);
    assertEquals(expected, actual);
    verify(pushRecordService, times(1)).getRecordsByEntry(any(), any());
  }

  @Test
  @DisplayName("Get records of device; success")
  public void getRecordsOfDeviceTest_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var entryRecordPayloadId =
        List.of(
            tuples(UUID.randomUUID(), 1),
            tuples(UUID.randomUUID(), 2),
            tuples(UUID.randomUUID(), 3),
            tuples(UUID.randomUUID(), 4));
    final var records =
        entryRecordPayloadId.stream()
            .map(
                function(
                    (entryId, recordId) ->
                        PushRecordHistoryDto.builder()
                            .entryId(entryId)
                            .payload("test payload")
                            .recordId(recordId)
                            .deviceId(deviceId)
                            .alias("testUserId")
                            .locale("kr")
                            .build()))
            .toList();
    when(pushRecordService.getRecordsByDeviceAndTags(eq(applicationId), eq(deviceId), eq(null), eq(0), eq(10)))
        .thenReturn(records);

    // when
    final var actual = pushService.getRecordsOfDevice(applicationId, deviceId, null, 0, 10);

    // then
    final var expected =
        entryRecordPayloadId.stream()
            .map(
                function(
                    (entryId, recordId) ->
                        PushRecordHistoryDto.builder()
                            .entryId(entryId)
                            .payload("test payload")
                            .recordId(recordId)
                            .deviceId(deviceId)
                            .alias("testUserId")
                            .locale("kr")
                            .build()))
            .toList();
    assertEquals(expected, actual);
    verify(pushRecordService, times(1))
        .getRecordsByDeviceAndTags(any(), any(), any(), any(), any());
  }

  @Test
  @DisplayName("Create template payload before publishing message; success")
  public void createTemplatePayloadTest_Success_BeforePublishing() {
    // given
    final var applicationId = UUID.randomUUID();
    final var productId = UUID.randomUUID();
    final var application = PushApplicationDetailDto.builder().applicationId(applicationId).build();
    final var templateEntryId = UUID.randomUUID();
    final var payloadInput =
        PushTemplatePayloadMock.builder()
            .productId(productId)
            .payloadId(1234)
            .entryId(templateEntryId)
            .locale("kr")
            .apnsPayload("test apns")
            .gcmPayload("test gcm")
            .defaultPayload("test default")
            .build();
    final var payload =
        PushTemplatePayloadDetailDto.builder()
            .productId(productId)
            .entryId(templateEntryId)
            .payloadId(1234)
            .apnsPayload("test apns")
            .gcmPayload("test gcm")
            .defaultPayload("test default")
            .locale("kr")
            .build();
    final var createPayload =
        CreatePushTemplatePayloadDto.builder()
            .productId(productId)
            .entryId(templateEntryId)
            .applicationId(applicationId)
            .locale("kr")
            .apnsPayload("test apns")
            .gcmPayload("test gcm")
            .defaultPayload("test default")
            .build();
    when(pushTemplateService.createPayload(eq(createPayload))).thenReturn(payload);

    // when
    final var actual = pushService.createTemplatePayload(productId, applicationId, payloadInput);

    // then
    final var expected =
        PushTemplatePayloadDetailDto.builder()
            .productId(productId)
            .entryId(templateEntryId)
            .payloadId(1234)
            .locale("kr")
            .apnsPayload("test apns")
            .gcmPayload("test gcm")
            .defaultPayload("test default")
            .build();
    assertEquals(expected, actual);
    verify(pushTemplateService, times(1)).createPayload(any());
  }

  @Test
  @DisplayName("Create template master method; success")
  public void createTemplateTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var templateEntryId = UUID.randomUUID();
    final var createTemplateEntry = CreatePushTemplateDto.builder()
        .productId(productId)
        .defaultLocale("kr")
        .name("test name")
        .description("test description")
        .applicationId(applicationId)
        .isBasicMode(false)
        .tags(Set.of())
        .build();
    final var entry = PushTemplateEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(templateEntryId)
        .name("test name")
        .description("test description")
        .defaultLocale("kr")
        .tags(Set.of())
        .build();
    final var createPayloads = List.of(
        CreatePushTemplatePayloadDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .locale("kr")
            .apnsPayload("테스트 APNS")
            .gcmPayload("테스트 GCM")
            .defaultPayload("테스트 DEFAULT")
            .build(),
        CreatePushTemplatePayloadDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .locale("en")
            .apnsPayload("test APNS")
            .gcmPayload("test GCM")
            .defaultPayload("test DEFAULT")
            .build());
    final var payloads = List.of(
        PushTemplatePayloadMock.builder()
            .productId(productId)
            .locale("kr")
            .apnsPayload("테스트 APNS")
            .gcmPayload("테스트 GCM")
            .defaultPayload("테스트 DEFAULT")
            .build(),
        PushTemplatePayloadMock.builder()
            .productId(productId)
            .locale("en")
            .apnsPayload("test APNS")
            .gcmPayload("test GCM")
            .defaultPayload("test DEFAULT")
            .build());
    final var payloadResults = List.of(
        PushTemplatePayloadDetailDto.builder()
            .productId(productId)
            .entryId(templateEntryId)
            .locale("kr")
            .apnsPayload("테스트 APNS")
            .gcmPayload("테스트 GCM")
            .defaultPayload("테스트 DEFAULT")
            .build(),
        PushTemplatePayloadDetailDto.builder()
            .productId(productId)
            .entryId(templateEntryId)
            .locale("en")
            .apnsPayload("test APNS")
            .gcmPayload("test GCM")
            .defaultPayload("test DEFAULT")
            .build());
    when(pushTemplateService.create(eq(createTemplateEntry))).thenReturn(entry);
    StreamUtils.zip(createPayloads.stream(), payloadResults.stream(), LambdaUtils::tuples)
        .forEach(
            consume(
                (createPayload, payload) ->
                    when(pushTemplateService.createPayload(eq(createPayload)))
                        .thenReturn(payload)));

    // when
    final var actual = pushService.createTemplate(
        productId,
        applicationId,
        PredefinedSector.PRIVILEGED_SECTORS,
        "test name",
        "test description",
        "kr",
        false,
        Set.of(),
        payloads);

    // then
    final var expected = PushTemplateDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(templateEntryId)
        .name("test name")
        .description("test description")
        .defaultLocale("kr")
        .tags(Set.of())
        .localizedPayloads(
            Map.of(
                "kr",
                PushTemplatePayloadDetailDto.builder()
                    .productId(productId)
                    .entryId(templateEntryId)
                    .locale("kr")
                    .apnsPayload("테스트 APNS")
                    .gcmPayload("테스트 GCM")
                    .defaultPayload("테스트 DEFAULT")
                    .build(),
                "en",
                PushTemplatePayloadDetailDto.builder()
                    .productId(productId)
                    .entryId(templateEntryId)
                    .locale("en")
                    .apnsPayload("test APNS")
                    .gcmPayload("test GCM")
                    .defaultPayload("test DEFAULT")
                    .build()))
        .build();
    assertEquals(expected, actual);
    verify(pushTemplateService, times(1)).create(any());
    verify(pushTemplateService, times(payloads.size())).createPayload(any());
  }

  @Test
  @DisplayName("Get template entry page; success")
  public void getTemplateEntriesTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var templateEntryId = UUID.randomUUID();
    final var entries =
        List.of(
            PushTemplateEntryDetailDto.builder()
                .productId(productId)
                .applicationId(applicationId)
                .entryId(templateEntryId)
                .name("test name 1")
                .build(),
            PushTemplateEntryDetailDto.builder()
                .productId(productId)
                .applicationId(applicationId)
                .entryId(templateEntryId)
                .name("test name 2")
                .build(),
            PushTemplateEntryDetailDto.builder()
                .productId(productId)
                .applicationId(applicationId)
                .entryId(templateEntryId)
                .name("test name 3")
                .build());
    when(pushTemplateService.getAll(eq(applicationId))).thenReturn(entries);

    // when
    final var actual = pushService.getTemplateEntries(
        applicationId,
        PredefinedSector.PRIVILEGED_SECTORS);

    // then
    final var expected = List.of(
        PushTemplateEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name 1")
            .build(),
        PushTemplateEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name 2")
            .build(),
        PushTemplateEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name 3")
            .build());

    assertEquals(expected, actual);
    verify(pushTemplateService, times(1)).getAll(any());
  }

  @Test
  @DisplayName("Get template detail; success")
  public void getTemplateTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var templateEntryId = UUID.randomUUID();
    final var safeSearch =
        SafeSearchTemplatePayloadDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .productId(productId)
            .build();
    final var template =
        PushTemplateDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name")
            .defaultLocale("kr")
            .localizedPayloads(
                Map.of(
                    "kr",
                    PushTemplatePayloadDetailDto.builder()
                        .locale("kr")
                        .productId(productId)
                        .entryId(templateEntryId)
                        .apnsPayload("test apns")
                        .gcmPayload("test gcm")
                        .defaultPayload("test default")
                        .build()))
            .build();
    when(pushTemplateService.get(eq(safeSearch))).thenReturn(template);

    // when
    final var actual = pushService.getTemplate(
        productId,
        applicationId,
        PredefinedSector.PRIVILEGED_SECTORS,
        templateEntryId);

    // then
    final var expected =
        PushTemplateDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name")
            .defaultLocale("kr")
            .localizedPayloads(
                Map.of(
                    "kr",
                    PushTemplatePayloadDetailDto.builder()
                        .productId(productId)
                        .locale("kr")
                        .entryId(templateEntryId)
                        .apnsPayload("test apns")
                        .gcmPayload("test gcm")
                        .defaultPayload("test default")
                        .build()))
            .build();

    assertEquals(expected, actual);
    verify(pushTemplateService, times(1)).get(any());
  }

  @Test
  @DisplayName("Update template meta; success")
  public void updateTemplateEntryMetaTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var templateEntryId = UUID.randomUUID();
    final var updateTemplateEntry =
        UpdatePushTemplateEntryMetaDto.builder()
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name")
            .description("test description")
            .defaultLocale("kr")
            .isBasicMode(false)
            .tags(Set.of())
            .build();
    final var entry =
        PushTemplateEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name")
            .description("test description")
            .defaultLocale("kr")
            .isBasicMode(false)
            .tags(Set.of())
            .build();
    when(pushTemplateService.updateTemplateEntryMeta(eq(updateTemplateEntry))).thenReturn(entry);

    // when
    final var actual =
        pushService.updateTemplateEntryMeta(
            productId,
            applicationId,
            templateEntryId,
            "test name",
            "test description",
            "kr",
            false,
            Set.of("ALL"),
            Set.of());

    // then
    final var expected =
        PushTemplateEntryDetailDto.builder()
            .productId(productId)
            .applicationId(applicationId)
            .entryId(templateEntryId)
            .name("test name")
            .description("test description")
            .defaultLocale("kr")
            .isBasicMode(false)
            .tags(Set.of())
            .sectors(Set.of())
            .build();
    assertEquals(expected, actual);
    verify(pushTemplateService, times(1)).updateTemplateEntryMeta(any());
  }

  @Test
  @DisplayName("Delete templates test; success")
  void deleteTemplateTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var templateEntryIds = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    final var safeSearch = SafeSearchTemplateEntryIdsDto.builder()
        .productId(productId)
        .entryIds(templateEntryIds)
        .build();
    doNothing().when(pushTemplateService).archivePayload(eq(safeSearch));
    doNothing().when(pushTemplateService).disable(eq(safeSearch));
    doNothing().when(resourceSectorService).disable(
        eq(productId),
        eq(ApplicationType.PUSH),
        eq(SectoredResourceType.TEMPLATE),
        eq(templateEntryIds));

    // when
    pushService.deleteTemplateEntry(productId, templateEntryIds);

    // then
    verify(pushTemplateService, times(1)).archivePayload(any());
    verify(pushTemplateService, times(1)).disable(any());
    verify(resourceSectorService, times(1)).disable(any(), any(), any(), any(Collection.class));
  }

  @Test
  @DisplayName("Map device and alias: success")
  public void mapAliasTest_Success() {
    // given
    final var productId = UUID.randomUUID();
    final var applicationId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var alias = "testAlias";

    // when
    pushService.mapAlias(productId, applicationId, deviceId, alias);

    // then
    verify(pushDeviceService, times(1)).createMapping(any(), any(), any(), any());
  }

  @ParameterizedTest
  @MethodSource("templatePersonalizeStream")
  void test_personalize(String personalizedContent, Map<String, String> parameters) {
    final var content = "총액: {{orderAmount}}";

    final var result = PushService.personalize(content, parameters);

    assertEquals(personalizedContent, result);
  }

  private static Stream<Arguments> templatePersonalizeStream() {
    return Stream.of(
        Arguments.of("총액: $100,000.00", Map.of("orderAmount", "$100,000.00")),
        Arguments.of("총액: 100000", Map.of("orderAmount", "100000")),
        Arguments.of("총액: *100000", Map.of("orderAmount", "*100000")),
        Arguments.of("총액: ^100000", Map.of("orderAmount", "^100000")),
        Arguments.of("총액: ?100000", Map.of("orderAmount", "?100000")),
        Arguments.of("총액: +100000", Map.of("orderAmount", "+100000"))
    );
  }

  @Test
  void getDevicesTest_applicationId_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var page = 1;
    final var size = 10;

    final Slice<PushDeviceWithAliasesResult> devices = new SliceImpl<>(
        List.of(
            PushDeviceWithAliasDetailDto.builder()
                .deviceId(UUID.randomUUID())
                .aliases(List.of())
                .build(),
            PushDeviceWithAliasDetailDto.builder()
                .deviceId(UUID.randomUUID())
                .aliases(List.of("alias1", "alias2"))
                .build(),
            PushDeviceWithAliasDetailDto.builder()
                .deviceId(UUID.randomUUID())
                .aliases(List.of("alias1"))
                .build()
        )
    );
    when(pushDeviceService.getDevicesWithAliases(any(SafeSearchByApplicationIdDto.class)))
        .thenReturn(devices);

    // when
    var result = pushService.getDevices(applicationId, page, size);

    // then
    assertThat(result).hasSize(3);
    verify(pushDeviceService).getDevicesWithAliases(any(SafeSearchByApplicationIdDto.class));
  }

  @Test
  void getDevicesTest_deviceId_Success() {
    // given
    final var applicationId = UUID.randomUUID();

    final var deviceId = UUID.randomUUID();
    final var device = PushDeviceWithAliasDetailDto.builder()
        .deviceId(deviceId)
        .aliases(List.of())
        .build();
    when(pushDeviceService.getDeviceWithAliases(any(SafeSearchByDeviceIdDto.class)))
        .thenReturn(device);

    // when
    var result = pushService.getDevice(applicationId, deviceId);

    // then
    assertThat(result).isNotNull();
    verify(pushDeviceService).getDeviceWithAliases(any(SafeSearchByDeviceIdDto.class));
  }

  @Test
  void getDevicesTest_alias_Success() {
    // given
    final var applicationId = UUID.randomUUID();
    final var page = 1;
    final var size = 10;

    final Slice<PushDeviceWithAliasesResult> devices = new SliceImpl<>(
        List.of(
            PushDeviceWithAliasDetailDto.builder()
                .deviceId(UUID.randomUUID())
                .aliases(List.of("alias1", "alias2"))
                .build(),
            PushDeviceWithAliasDetailDto.builder()
                .deviceId(UUID.randomUUID())
                .aliases(List.of("alias1", "alias3"))
                .build()
        )
    );
    when(pushDeviceService.getDevicesWithAliases(any(SafeSearchByAliasDto.class)))
        .thenReturn(devices);

    // when
    var result = pushService.getDevices(applicationId, "alias1", page, size);

    // then
    assertThat(result).hasSize(2);
    assertThat(result).allSatisfy(
        device -> assertThat(device.aliases()).contains("alias1")
    );
    verify(pushDeviceService).getDevicesWithAliases(any(SafeSearchByAliasDto.class));
  }
}
