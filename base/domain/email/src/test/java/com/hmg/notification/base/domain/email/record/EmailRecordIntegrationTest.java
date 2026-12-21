package com.hmg.notification.base.domain.email.record;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

//@Slf4j
//@DataJpaTest
//@AutoConfigureTestDatabase
//@Import({AuroraConfig.class, EmailRecordService.class})
public class EmailRecordIntegrationTest {
//
//  private final EmailRecordService service;
//  private final EntityManager entityManager;
//  private final ObjectMapper objectMapper;
//
//  public EmailRecordIntegrationTest(
//      @Autowired final EmailRecordService emailRecordService,
//      @Autowired final EntityManager entityManager) {
//    this.service = emailRecordService;
//    this.entityManager = entityManager;
//    this.objectMapper = new ObjectMapper();
//    objectMapper.registerModule(new JavaTimeModule());
//    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
//  }
//
//  @Test
//  public void createRecordTest_Success() {
//    // given
//    var productId = UUID.randomUUID();
//    var applicationId = UUID.randomUUID();
//    var entryId = UUID.randomUUID();
//    var createRecord =
//        CreateRecordDto.builder()
//            .entryId(entryId)
//            .productId(productId)
//            .applicationId(applicationId)
//            .toEmail("test@to.email")
//            .fromEmail("test@from.email")
//            .subject("Test Subject")
//            .html("<html><body>test</body></html>")
//            .text("test")
//            .attachments(
//                List.of(
//                    EmailPayloadAttachmentDetailDto.builder()
//                        .productId(productId)
//                        .filename("test1")
//                        .size(123L)
//                        .payloadId(1234)
//                        .build(),
//                    EmailPayloadAttachmentDetailDto.builder()
//                        .productId(productId)
//                        .filename("test2")
//                        .size(456L)
//                        .payloadId(5678)
//                        .build()))
//            .build();
//
//    // when
//    var result = assertDoesNotThrow(() -> service.createRecord(createRecord));
//    entityManager.flush();
//    entityManager.clear();
//
//    log.info("result: {}", result);
//
//    // then
//    assertEquals(entryId, result.entryId());
//    assertEquals(applicationId, result.applicationId());
//    assertNotNull(result.attachments());
//    assertEquals(2, result.attachments().size());
//
//    var builder = entityManager.getCriteriaBuilder();
//
//    var recordCountQuery = builder.createQuery(Long.class);
//    var recordRoot = recordCountQuery.from(EmailRecordEntity.class);
//    recordCountQuery.select(builder.count(recordRoot));
//    assertEquals(1L, entityManager.createQuery(recordCountQuery).getSingleResult());
//
//    var attachmentCountQuery = builder.createQuery(Long.class);
//    var attachmentRoot = attachmentCountQuery.from(EmailRecordAttachmentEntity.class);
//    attachmentCountQuery.select(builder.count(attachmentRoot));
//    assertEquals(2L, entityManager.createQuery(attachmentCountQuery).getSingleResult());
//  }
//
//  @Test
//  public void getRecordsTest_Success() throws JsonProcessingException {
//    // given
//    var productId = UUID.randomUUID();
//    var applicationId = UUID.randomUUID();
//    var entryId = UUID.randomUUID();
//    var createRecord =
//        CreateRecordDto.builder()
//            .entryId(entryId)
//            .applicationId(applicationId)
//            .toEmail("test@to.email")
//            .fromEmail("test@from.email")
//            .subject("Test Subject")
//            .html("<html><body>test</body></html>")
//            .text("test")
//            .attachments(
//                List.of(
//                    EmailPayloadAttachmentDetailDto.builder()
//                        .productId(productId)
//                        .filename("test1")
//                        .size(123L)
//                        .payloadId(1234)
//                        .build(),
//                    EmailPayloadAttachmentDetailDto.builder()
//                        .productId(productId)
//                        .filename("test2")
//                        .size(456L)
//                        .payloadId(5678)
//                        .build()))
//            .build();
//
//    var safeSearch =
//        SafeSearchByRecordEntryDto.builder().applicationId(applicationId).entryId(entryId).build();
//    var pageRequest = PageRequest.of(0, 10);
//
//    // when
//    var expected = assertDoesNotThrow(() -> service.createRecord(createRecord));
//    entityManager.flush();
//    entityManager.clear();
//
//    var actual = assertDoesNotThrow(() -> service.getRecords(safeSearch, pageRequest));
//    entityManager.flush();
//    entityManager.clear();
//
//    log.info("actual: {}", actual.getContent());
//
//    // then
//    assertEquals(
//        objectMapper.writeValueAsString(expected),
//        objectMapper.writeValueAsString(actual.getContent().get(0)));
//    assertEquals(1L, actual.getTotalElements());
//    assertEquals(2L, CollectionUtils.size(actual.getContent().get(0).attachments()));
//  }
}
