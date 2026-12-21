package com.hmg.notification.backends.email;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.email.model.vo.SendEmailAttachment;
import com.hmg.notification.backends.email.model.vo.SendEmailContent;
import com.hmg.notification.backends.email.model.vo.SendEmailWithContentsAndAttachmentsRequest;
import com.hmg.notification.base.common.api.enumerate.PredefinedSector;
import com.hmg.notification.base.common.dto.admin.enumerate.SendType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailDeliveryType;
import com.hmg.notification.base.common.dto.email.enumerate.EmailRecordStatusType;
import com.hmg.notification.base.common.record.EmailRecordSearchOptions;
import com.hmg.notification.base.domain.admin.applications.email.model.dto.EmailApplicationDetailDto;
import com.hmg.notification.base.domain.admin.resource.sector.ResourceSectorService;
import com.hmg.notification.base.domain.email.record.EmailRecordService;
import com.hmg.notification.base.domain.email.record.model.dto.CreateRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordAttachmentDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto.EmailRecordDetailDtoBuilder;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordEntryDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByMessage;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordEntryDto;
import com.hmg.notification.base.domain.email.template.EmailTemplateService;
import com.hmg.notification.base.domain.email.template.model.dto.CreateEmailTemplateDto;
import com.hmg.notification.base.domain.email.template.model.dto.CreateTemplatePayloadDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailPayloadAttachmentDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplateEntryPayloadsDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.EmailTemplatePayloadDetailDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplateEntryDto;
import com.hmg.notification.base.domain.email.template.model.dto.SafeSearchByTemplatePayloadDto;
import com.hmg.notification.base.domain.email.template.model.dto.UpdateMetaDto;
import com.hmg.notification.base.domain.email.webhook.EmailWebhookService;
import com.hmg.notification.infra.datasource.redis.SimpleCacheRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockMultipartFile;

class EmailServiceTest {

  private final AwsEmailClient awsEmailClient;
  private final AwsS3Client awsS3Client;
  private final EmailTemplateService templateService;
  private final EmailRecordService recordService;
  private final ResourceSectorService resourceSectorService;
  private final EmailWebhookService webhookService;
  private final SimpleCacheRepository simpleCacheRepository;

  private final EmailService emailService;

  private static final String DEFAULT_CSP_PAYER = null;

  public EmailServiceTest() {
    this.awsEmailClient = mock(AwsEmailClient.class);
    this.awsS3Client = mock(AwsS3Client.class);
    this.templateService = mock(EmailTemplateService.class);
    this.recordService = mock(EmailRecordService.class);
    this.webhookService = mock(EmailWebhookService.class);
    this.resourceSectorService = mock(ResourceSectorService.class);
    this.simpleCacheRepository = mock(SimpleCacheRepository.class);

    this.emailService = new EmailService(
        this.awsEmailClient,
        this.awsS3Client,
        this.templateService,
        this.recordService,
        this.webhookService,
        this.resourceSectorService,
        this.simpleCacheRepository);
  }

  @Test
  @DisplayName("Create template entry; success")
  public void createTemplateEntryTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var createTemplate = CreateEmailTemplateDto.builder()
        .productId(productId)
        .name("test name")
        .description("test description")
        .build();
    var templateEntry = EmailTemplateEntryDetailDto.builder()
        .entryId(entryId)
        .name("test name")
        .description("test description")
        .enabled(true)
        .build();
    when(templateService.createTemplate(eq(createTemplate))).thenReturn(templateEntry);

    // when
    var actual = emailService.createTemplateEntry(
        productId,
        PredefinedSector.PRIVILEGED_SECTORS,
        "test name",
        "test description");

    // then
    var expected = EmailTemplateEntryDetailDto.builder()
        .entryId(entryId)
        .name("test name")
        .description("test description")
        .enabled(true)
        .sectors(Set.of())
        .build();
    assertEquals(expected, actual);
    verify(templateService, times(1)).createTemplate(any());
  }

  @Test
  @DisplayName("Get template entry page; success")
  public void getTemplateEntriesTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var entryIds = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    var templateEntries = entryIds.stream()
        .map(entryId -> EmailTemplateEntryPayloadsDetailDto.builder()
            .entryId(entryId)
            .productId(productId)
            .enabled(true)
            .name("test name")
            .description("test description")
            .build())
        .toList();
    when(templateService.getAllTemplatesWithPayloads(eq(productId))).thenReturn(templateEntries);

    // when
    var actual = emailService.getTemplates(productId);

    // then
    var expected = entryIds.stream()
        .map(entryId -> EmailTemplateEntryPayloadsDetailDto.builder()
            .entryId(entryId)
            .productId(productId)
            .enabled(true)
            .name("test name")
            .description("test description")
            .build())
        .toList();
    assertEquals(expected, actual);
    verify(templateService, times(1)).getAllTemplatesWithPayloads(any());
  }

  @Test
  @DisplayName("Get template payload with attachments; success")
  public void getTemplatePayloadWithAttachmentsTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var safeSearch = SafeSearchByTemplateEntryDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();
    var payload = EmailTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(1234)
        .subject("test subject")
        .text("test text")
        .html("text html")
        .attachments(List.of(
            EmailPayloadAttachmentDetailDto.builder()
                .productId(productId)
                .payloadId(1234)
                .attachmentId(9012)
                .filename("test1.xml")
                .build(),
            EmailPayloadAttachmentDetailDto.builder()
                .productId(productId)
                .payloadId(1234)
                .attachmentId(5678)
                .filename("test2.xml")
                .build()))
        .build();
    when(templateService.getPayload(eq(safeSearch))).thenReturn(payload);

    // when
    var actual = emailService.getTemplatePayload(productId, entryId);

    // then
    var expected = EmailTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .payloadId(1234)
        .subject("test subject")
        .text("test text")
        .html("text html")
        .attachments(List.of(
            EmailPayloadAttachmentDetailDto.builder()
                .productId(productId)
                .payloadId(1234)
                .attachmentId(9012)
                .filename("test1.xml")
                .build(),
            EmailPayloadAttachmentDetailDto.builder()
                .productId(productId)
                .payloadId(1234)
                .attachmentId(5678)
                .filename("test2.xml")
                .build()))
        .build();
    assertEquals(expected, actual);
    verify(templateService, times(1)).getPayload(any(SafeSearchByTemplateEntryDto.class));
  }

  @Test
  @DisplayName("Update template entry meta; success")
  public void updateTemplateEntryMetaTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var safeSearch = SafeSearchByTemplateEntryDto.builder()
        .productId(productId)
        .entryId(entryId)
        .build();
    var update = UpdateMetaDto.builder()
        .name("changed test name")
        .description("changed test description")
        .build();
    var entry = EmailTemplateEntryDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .name("changed test name")
        .description("changed test description")
        .enabled(true)
        .build();
    when(templateService.updateTemplateEntryMeta(eq(safeSearch), eq(update))).thenReturn(entry);

    // when
    var actual = emailService.updateTemplateEntryMeta(
        productId,
        entryId,
        "changed test name",
        "changed test description",
        PredefinedSector.PRIVILEGED_SECTORS);

    // then
    var expected = EmailTemplateEntryDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .name("changed test name")
        .description("changed test description")
        .enabled(true)
        .sectors(Set.of())
        .build();
    assertEquals(expected, actual);
    verify(templateService, times(1)).updateTemplateEntryMeta(any(), any());
  }

  @Test
  @DisplayName("Update template payload; success")
  public void updateTemplatePayloadTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var createPayload = CreateTemplatePayloadDto.builder()
        .productId(productId)
        .entryId(entryId)
        .deliveryType(EmailDeliveryType.GENERAL)
        .subject("test subject")
        .text("test text")
        .html("test html")
        .build();
    var payload = EmailTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .deliveryType(EmailDeliveryType.GENERAL)
        .subject("test subject")
        .text("test text")
        .html("test html")
        .build();
    when(templateService.createPayload(eq(createPayload))).thenReturn(payload);

    // when
    var actual = emailService.updateTemplatePayload(
        productId,
        entryId,
        EmailDeliveryType.GENERAL,
        "test subject",
        "test text",
        "test html");

    // then
    var expected = EmailTemplatePayloadDetailDto.builder()
        .productId(productId)
        .entryId(entryId)
        .deliveryType(EmailDeliveryType.GENERAL)
        .subject("test subject")
        .text("test text")
        .html("test html")
        .build();
    assertEquals(expected, actual);
    verify(templateService, times(1)).createPayload(any());
  }

  @Test
  @DisplayName("Send single plain email; success")
  public void sendTest_Success_Single() {
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var application = EmailApplicationDetailDto.builder()
        .applicationId(applicationId)
        .fromEmail("test@from.email")
        .fromName("test from name")
        .build();
    var recordEntryId = UUID.randomUUID();
    var recordEntry = EmailRecordEntryDetailDto.builder()
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .build();
    var attachments = List.of(
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test filename 1")
            .location("test s3 location 1")
            .build(),
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test filename 2")
            .location("test s3 location 2")
            .build());
    var payload = EmailTemplatePayloadDetailDto.builder()
        .payloadId(123)
        .subject("test subject")
        .text("test text")
        .html("test html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .attachments(attachments)
        .build();
    var personalAttachments = List.of(
        new MockMultipartFile("test filename 1", new byte[12]),
        new MockMultipartFile("test filename 1", new byte[12]));
    var is1 = mock(InputStream.class);
    var is2 = mock(InputStream.class);
    var createRecord = CreateRecordDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .fromEmail("test@from.email")
        .fromName("test from name")
        .toEmail("test@to.email")
        .toName("test to name")
        .subject("test subject")
        .text("test text")
        .html("test html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .attachments(attachments)
        .payloadId(123)
        .templateName("test template name")
        .build();
    var record = EmailRecordDetailDto.builder()
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .recordId(1234)
        .payloadId(123)
        .templateName("test template name")
        .fromEmail("test@from.email")
        .fromName("test from name")
        .toEmail("test@to.email")
        .toName("test to name")
        .subject("test subject")
        .text("test text")
        .html("test html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .status(EmailRecordStatusType.REQUEST_ACCEPTED)
        .build();
    var emailContent = SendEmailWithContentsAndAttachmentsRequest.builder()
        .configurationSet(applicationId.toString())
        .messageId("<" + recordEntryId + ":1234>")
        .fromEmail("test@from.email")
        .fromName("test from name")
        .toEmail("test@to.email")
        .toName("test to name")
        .subject("test subject")
        .text("test text")
        .html("test html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .personalAttachments(personalAttachments)
        .payloadAttachments(List.of(
            SendEmailAttachment.builder().filename("test filename 1").is(is1).build(),
            SendEmailAttachment.builder().filename("test filename 2").is(is2).build()))
        .personalContents(null)
        .payloadContents(Collections.emptyList())
        .build();
    var safeSearch = SafeSearchByRecordDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .recordId(1234)
        .build();
    var updatedRecord = EmailRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .recordId(1234)
        .fromEmail("test@from.email")
        .fromName("test from name")
        .toEmail("test@to.email")
        .toName("test to name")
        .subject("test subject")
        .text("test text")
        .html("text html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .awsMessageId("testAwsMessageId")
        .attachments(List.of(
            EmailRecordAttachmentDetailDto.builder()
                .filename("test filename 1")
                .location("test s3 location 1")
                .build(),
            EmailRecordAttachmentDetailDto.builder()
                .filename("test filename 2")
                .location("test s3 location 2")
                .build()))
        .status(EmailRecordStatusType.REQUEST_SUBMITTED)
        .payloadId(123)
        .templateName("test template name")
        .build();
    when(recordService.createRecord(eq(createRecord))).thenReturn(record);
    when(awsS3Client.getAttachmentByteInputStream(eq("test s3 location 1"))).thenReturn(is1);
    when(awsS3Client.getAttachmentByteInputStream(eq("test s3 location 2"))).thenReturn(is2);
    when(awsEmailClient.sendSingle(eq(emailContent))).thenReturn("testAwsMessageId");
    when(recordService.updateRecordStatusAsRequestSubmitted(
        eq(safeSearch),
        eq("testAwsMessageId"))).thenReturn(updatedRecord);

    // when
    var actual = emailService.send(
        productId,
        application,
        recordEntry,
        "test@to.email",
        "test to name",
        application.fromEmail(),
        application.fromName(),
        payload,
        "test template name",
        null,
        null,
        personalAttachments);

    // then
    var expected = EmailRecordDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(recordEntryId)
        .recordId(1234)
        .fromEmail("test@from.email")
        .fromName("test from name")
        .toEmail("test@to.email")
        .toName("test to name")
        .subject("test subject")
        .text("test text")
        .html("text html")
        .deliveryType(EmailDeliveryType.GENERAL)
        .status(EmailRecordStatusType.REQUEST_SUBMITTED)
        .awsMessageId("testAwsMessageId")
        .attachments(List.of(
            EmailRecordAttachmentDetailDto.builder()
                .filename("test filename 1")
                .location("test s3 location 1")
                .build(),
            EmailRecordAttachmentDetailDto.builder()
                .filename("test filename 2")
                .location("test s3 location 2")
                .build()))
        .awsMessageId("testAwsMessageId")
        .payloadId(123)
        .templateName("test template name")
        .build();
    assertEquals(expected, actual);
    verify(recordService, times(1)).createRecord(any(CreateRecordDto.class));
    verify(awsS3Client, times(2)).getAttachmentByteInputStream(any());
    verify(awsEmailClient, times(1)).sendSingle(any());
    verify(recordService, times(1)).updateRecordStatusAsRequestSubmitted(any(), any());
  }

  @Test
  @DisplayName("Create record entry; success")
  public void createRecordEntryTest_Success() {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var senderEmail = "test@example.com";
    var templateId = UUID.randomUUID();
    var templateName = "templateName";
    var sendType = SendType.SINGLE;
    var entry = EmailRecordEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(entryId)
        .sendType(sendType)
        .build();
    when(recordService.createRecordEntry(
        eq(productId),
        eq(applicationId),
        eq(senderEmail),
        eq(templateId),
        eq(templateName),
        eq(sendType))).thenReturn(entry);

    // when
    var actual = emailService.createRecordEntry(
        productId,
        applicationId,
        senderEmail,
        templateId,
        templateName,
        sendType);

    // then
    var expected = EmailRecordEntryDetailDto.builder()
        .productId(productId)
        .applicationId(applicationId)
        .entryId(entryId)
        .sendType(sendType)
        .build();
    assertEquals(expected, actual);
    verify(recordService, times(1)).createRecordEntry(any(), any(), any(), any(), any(), any());
  }

  @Test
  @DisplayName("Get record entry page; success")
  public void getRecordEntriesByApplicationIdTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Order.desc("publishedAt")));
    var entryIds = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    var from = ZonedDateTime.now();
    var to = ZonedDateTime.now();
    var entries = new PageImpl<>(
        entryIds.stream()
            .map(entryId -> EmailRecordEntryDetailDto.builder()
                .applicationId(applicationId)
                .entryId(entryId)
                .build())
            .toList(), pageRequest, 3L);
    when(recordService.getRecordEntriesByApplicationId(
        eq(applicationId),
        eq(from),
        eq(to),
        eq(pageRequest))).thenReturn(entries);

    // when
    var actual = emailService.getRecordEntriesByApplicationId(
        applicationId,
        from,
        to,
        0,
        10,
        "publishedAt");

    // then
    var expected = new PageImpl<>(
        entryIds.stream()
            .map(entryId -> EmailRecordEntryDetailDto.builder()
                .applicationId(applicationId)
                .entryId(entryId)
                .build())
            .toList(), pageRequest, 3L);
    assertEquals(expected, actual);
    verify(recordService, times(1)).getRecordEntriesByApplicationId(any(), any(), any(), any());
  }

  @Test
  @DisplayName("Get record page; success")
  public void getDetailRecordsTest_Success() {
    // given
    var applicationId = UUID.randomUUID();
    var entryId = UUID.randomUUID();
    var safeSearch = SafeSearchByRecordEntryDto.builder()
        .entryId(entryId)
        .applicationId(applicationId)
        .build();
    var pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Order.desc("createdAt")));
    var records =
        new PageImpl<>(
            List.of(
                EmailRecordDetailDto.builder()
                    .applicationId(applicationId)
                    .entryId(entryId)
                    .recordId(1234)
                    .build(),
                EmailRecordDetailDto.builder()
                    .applicationId(applicationId)
                    .entryId(entryId)
                    .recordId(5678)
                    .build()));
    var now = ZonedDateTime.now();
    when(recordService.getRecords(
        eq(safeSearch), eq(now.minusMonths(1)), eq(now),
        eq(pageRequest))).thenReturn(records);

    // when
    var actual = emailService.getDetailedRecords(
        applicationId, entryId, null, now.minusMonths(1), now, 0,
        10, "createdAt");

    // then
    var expected = new PageImpl<>(List.of(
        EmailRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(entryId)
            .recordId(1234)
            .build(),
        EmailRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(entryId)
            .recordId(5678)
            .build()));
    assertEquals(expected, actual);
    verify(recordService, times(1)).getRecords(any(), any(), any(ZonedDateTime.class), any());
  }

  @ParameterizedTest
  @MethodSource("templatePersonalizeStream")
  void test_personalize(String personalizedContent, Map<String, String> parameters) {
    final var content = "<html>{{orderAmount}}</html>";

    final var result = EmailService.personalize(content, parameters);

    assertEquals(personalizedContent, result);
  }

  private static Stream<Arguments> templatePersonalizeStream() {
    return Stream.of(
        Arguments.of("<html>$100,000.00</html>", Map.of("orderAmount", "$100,000.00")),
        Arguments.of("<html>100000</html>", Map.of("orderAmount", "100000")),
        Arguments.of("<html>*100000</html>", Map.of("orderAmount", "*100000")),
        Arguments.of("<html>^100000</html>", Map.of("orderAmount", "^100000")),
        Arguments.of("<html>?100000</html>", Map.of("orderAmount", "?100000")),
        Arguments.of("<html>+100000</html>", Map.of("orderAmount", "+100000"))
    );
  }

  @Test
  public void resendWithSameMessageIdTest_Success() throws IOException {
    // given
    var productId = UUID.randomUUID();
    var applicationId = UUID.randomUUID();
    var recordEntryId = UUID.randomUUID();
    var from = ZonedDateTime.now().minusDays(1L);
    var to = ZonedDateTime.now();
    var page = 0;
    var size = 10;

    var searchOptions = EmailRecordSearchOptions.builder()
        .status(EmailRecordStatusType.REQUEST_SUBMITTED.toString())
        .recordId(recordEntryId)
        .from(from)
        .to(to)
        .build();
    var recordBuilders = List.of(
        EmailRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .recordId(1234)
            .bulkRecordNumber(1111L)
            .payloadId(2345)
            .fromEmail("from1@test.email.com")
            .fromName("testFrom1Name")
            .toEmail("to1@test.email.com")
            .toName("testTo1Name")
            .subject("test subject 1")
            .html("test html 1")
            .text("test text 1")
            .deliveryType(EmailDeliveryType.GENERAL)
            .status(EmailRecordStatusType.REQUEST_SUBMITTED),
        EmailRecordDetailDto.builder()
            .applicationId(applicationId)
            .entryId(recordEntryId)
            .recordId(5678)
            .bulkRecordNumber(2222L)
            .payloadId(2345)
            .fromEmail("from2@test.email.com")
            .fromName("testFrom2Name")
            .toEmail("to2@test.email.com")
            .toName("testTo2Name")
            .subject("test subject 2")
            .html("test html 2")
            .text("test text 2")
            .deliveryType(EmailDeliveryType.GENERAL)
            .status(EmailRecordStatusType.REQUEST_SUBMITTED)
    );
    var records = recordBuilders.stream().map(EmailRecordDetailDtoBuilder::build).toList();
    var recordSlice = new SliceImpl<>(records);

    var contents = List.of(
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test1.jpg")
            .location("test1.jpg/location/s3/object/key")
            .build(),
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test2.png")
            .location("test2.png/location/s3/object/key")
            .build()
    );
    var attachments = List.of(
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test1.txt")
            .location("test1.txt/location/s3/object/key")
            .build(),
        EmailPayloadAttachmentDetailDto.builder()
            .filename("test2.xsl")
            .location("test2.xsl/location/s3/object/key")
            .build()
    );
    var safeSearchByPayload = SafeSearchByTemplatePayloadDto.builder()
        .productId(productId)
        .payloadId(2345)
        .build();
    var payload = EmailTemplatePayloadDetailDto.builder()
        .productId(productId)
        .payloadId(2345)
        .contents(contents)
        .attachments(attachments)
        .build();

    var application = EmailApplicationDetailDto.builder()
        .applicationId(applicationId)
        .build();

    when(recordService.getRecords(
        eq(productId),
        eq(searchOptions),
        eq(PredefinedSector.PRIVILEGED_SECTORS),
        eq(PageRequest.of(page, size))))
        .thenReturn(recordSlice);
    when(templateService.getPayload(eq(safeSearchByPayload)))
        .thenReturn(payload);
    var contentInputStreams = List.of(
        SendEmailContent.builder()
            .cid("test1.jpg")
            .is(mock(InputStream.class))
            .filename("test1.jpg")
            .build(),
        SendEmailContent.builder()
            .cid("test2.png")
            .is(mock(InputStream.class))
            .filename("test2.png")
            .build());
    var attachmentInputStreams = List.of(
        SendEmailAttachment.builder()
            .filename("test1.txt")
            .is(mock(InputStream.class))
            .build(),
        SendEmailAttachment.builder()
            .filename("test2.xsl")
            .is(mock(InputStream.class))
            .build()
    );
    for (var i = 0; i < 2; i++) {
      var contentIs = contentInputStreams.get(i).is();
      var attachmentIs = attachmentInputStreams.get(i).is();
      when(contentIs.readAllBytes()).thenReturn(("testContentBytes" + i).getBytes());
      when(attachmentIs.readAllBytes()).thenReturn(("testAttachmentBytes" + i).getBytes());
      when(awsS3Client.getAttachmentByteInputStream(eq(contents.get(i).location())))
          .thenReturn(contentIs);
      when(awsS3Client.getAttachmentByteInputStream(eq(attachments.get(i).location())))
          .thenReturn(attachmentIs);
    }
    for (var i = 0; i < 2; i++) {
      var record = records.get(i);
      var emailContent = SendEmailWithContentsAndAttachmentsRequest.builder()
          .configurationSet(applicationId.toString())
          .messageId("<" + recordEntryId.toString() + ":" + record.bulkRecordNumber() + ">")
          .fromEmail(record.fromEmail())
          .fromName(record.fromName())
          .toEmail(record.toEmail())
          .toName(record.toName())
          .subject(record.subject())
          .text(record.text())
          .html(record.html())
          .deliveryType(record.deliveryType())
          .payloadContents(List.of(
              SendEmailContent.builder()
                  .cid("test1.jpg")
                  .is(mock(ByteArrayInputStream.class))
                  .filename("test1.jpg")
                  .build(),
              SendEmailContent.builder()
                  .cid("test2.png")
                  .is(mock(ByteArrayInputStream.class))
                  .filename("test2.png")
                  .build()))
          .payloadAttachments(List.of(
              SendEmailAttachment.builder()
                  .filename("test1.txt")
                  .is(mock(ByteArrayInputStream.class))
                  .build(),
              SendEmailAttachment.builder()
                  .filename("test2.xsl")
                  .is(mock(ByteArrayInputStream.class))
                  .build()
          ))
          .build();
      var safeSearchByRecord = SafeSearchByRecordDto.builder()
          .productId(productId)
          .applicationId(applicationId)
          .recordId(record.recordId())
          .build();
      when(awsEmailClient.sendSingle(argThat(req -> {
        return req != null && req.messageId().equals(emailContent.messageId());
      })))
          .thenReturn("testMessageId_" + i);

      when(recordService.updateRecordStatusAsRequestSubmitted(
          eq(safeSearchByRecord),
          eq("testMessageId_" + i)))
          .thenReturn(recordBuilders.get(i).awsMessageId("testMessageId_" + i).build());
    }

    // when
    var actual = emailService.resendWithSameMessageId(
        productId,
        application,
        recordEntryId,
        from,
        to,
        page,
        size);

    // then
    var expected = new ArrayList<EmailRecordDetailDto>();
    for (var i = 0; i < 2L; i++) {
      expected.add(recordBuilders.get(i).awsMessageId("testMessageId_" + i).build());
    }
    assertEquals(expected, actual);
    verify(recordService, times(1)).getRecords(any(UUID.class), any(), any(), any());
    verify(templateService, times(1)).getPayload(any(SafeSearchByTemplatePayloadDto.class));
    verify(awsS3Client, times(4)).getAttachmentByteInputStream(any());
    verify(
        awsEmailClient,
        times(2)).sendSingle(any(SendEmailWithContentsAndAttachmentsRequest.class));
  }

  @Test
  void delivered_update_resultCode() {
    // given
    final var messageId = "test-message-id";
    final var recipientEmail = "recipient@example.com";
    final var timestamp = ZonedDateTime.now();
    final var expectedResultCode = "2.0.0"; // matches EmailService.SMTP_ENHANCED_STATUS_CODE_DELIVERED

    when(recordService.updateRecordStatusAsDelivered(any(), any(), any()))
        .thenReturn(EmailRecordDetailDto.builder()
            .entryId(UUID.randomUUID())
            .recordId(1)
            .status(EmailRecordStatusType.DELIVERED)
            .build());

    // when
    final var result = emailService.delivered(
        messageId, List.of(recipientEmail), timestamp);

    // then
    assertEquals(1, result.size());

    ArgumentCaptor<SafeSearchByMessage> safeSearchCaptor = ArgumentCaptor.forClass(SafeSearchByMessage.class);
    verify(recordService).updateRecordStatusAsDelivered(safeSearchCaptor.capture(), eq(timestamp), eq(expectedResultCode));
    assertEquals(messageId, safeSearchCaptor.getValue().messageId());
    assertEquals(recipientEmail, safeSearchCaptor.getValue().recipientEmail());
  }
}
