package com.hmg.notification.integration.api.send.controller;

import static com.hmg.notification.base.web.auth.config.HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER;
import static com.hmg.notification.base.web.auth.config.HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.type.CollectionType;
import com.hmg.notification.base.domain.send.excel.ExcelReceiver;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.integration.api.send.config.AbstractIntegrationTest;
import com.hmg.notification.integration.api.send.config.TestcontainersConfig;
import com.hmg.notification.integration.api.send.model.auth.CachedApiKey;
import com.hmg.notification.integration.api.send.model.communication.FileRecipientGroupResponse;
import com.hmg.notification.integration.api.send.model.communication.recipient.RecipientPageResponse;
import com.hmg.notification.integration.api.send.model.communication.recipient.SmsRecipientResponse;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@Import(TestcontainersConfig.class)
@AutoConfigureMockMvc
@ActiveProfiles(profiles = "test")
public class RecipientApiControllerTest extends AbstractIntegrationTest {

  private int totalRecipients = 0;

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private RedisTemplate<String, String> redisTemplate;

  @Autowired
  private ObjectMapper objectMapper;

  private static final UUID TEST_API_KEY = UUID.randomUUID();
  private static final UUID TEST_PRODUCT_ID = UUID.randomUUID();
  private static final UUID TEST_APPLICATION_ID = UUID.randomUUID();
  private static final CachedApiKey TEST_CACHED_API_KEY =
      new CachedApiKey(TEST_API_KEY, TEST_PRODUCT_ID, TEST_APPLICATION_ID, true, null, null, null, null);

  private static final RequestBinding TEST_REQUEST_BINDING = new RequestBinding() {
    @Override public boolean isApi() { return false; }
    @Override public UUID productId() { return TEST_PRODUCT_ID; }
    @Override public UUID applicationId() { return TEST_APPLICATION_ID; }
    @Override public ApplicationRegion region() { return ApplicationRegion.KR; }
  };

  @BeforeEach
  void setUp() throws JacksonException {
    redisTemplate.opsForValue().set("auth:" + TEST_API_KEY, objectMapper.writeValueAsString(TEST_CACHED_API_KEY));
  }

  @Test
  void uploadSmsRecipientsTest_Success() throws Exception {
    // given
    MockMultipartFile file = new MockMultipartFile(
        "file",
        "sms-example-1200.xlsx",
        MediaType.MULTIPART_FORM_DATA_VALUE,
        new ClassPathResource("sms-example-1200.xlsx").getInputStream()
    );

    // when
    MvcResult mvcResult = mockMvc.perform(multipart("/api/v1/sms/bulk-recipients")
            .file(file)
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        // then
        .andExpect(status().isOk())
        .andReturn();

    FileRecipientGroupResponse result = (FileRecipientGroupResponse) mvcResult.getAsyncResult();

    assertThat(result).isNotNull();
    var generatedKeys = redisTemplate.keys("recipient:sms:" + result.groupId() + "*");
    assertThat(generatedKeys).isNotEmpty();
    generatedKeys.removeIf(key -> key.contains("lastChunkIndex"));
    generatedKeys.removeIf(key -> key.contains("totalCount"));
    generatedKeys.removeIf(key -> key.contains("parameterKeys"));
    var chunks = redisTemplate.opsForValue().multiGet(generatedKeys);
    assertThat(chunks).isNotNull();

    CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, ExcelReceiverType.SMS.getTargetClass());
    for (var chunk : chunks) {
      var recipientsInChunk = objectMapper.<List<ExcelReceiver>>readValue(chunk, collectionType);
      totalRecipients += recipientsInChunk.size();
    }
    assertThat(totalRecipients).isEqualTo(1200);
  }

  @Test
  void getSmsRecipients_Success() throws Exception {
    // given
    MockMultipartFile file = new MockMultipartFile(
        "file",
        "sms-example-1200.xlsx",
        MediaType.MULTIPART_FORM_DATA_VALUE,
        new ClassPathResource("sms-example-1200.xlsx").getInputStream()
    );
    MvcResult uploadMvcResult = mockMvc.perform(multipart("/api/v1/sms/bulk-recipients")
            .file(file)
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        .andExpect(status().isOk())
        .andReturn();

    FileRecipientGroupResponse uploadResult = (FileRecipientGroupResponse) uploadMvcResult.getAsyncResult();

    assertThat(uploadResult).isNotNull();
    UUID groupId = uploadResult.groupId();

    // when
    MvcResult getMvcResult = mockMvc.perform(get("/api/v1/sms/bulk-recipients")
            .queryParam("groupId", groupId.toString())
            .queryParam("page", "0")
            .queryParam("size", "100")
            .header(X_HMG_NOTIFICATION_API_KEY_HEADER, TEST_API_KEY.toString())
            .header(X_HMG_NOTIFICATION_PRODUCT_ID_HEADER, TEST_PRODUCT_ID.toString())
            .requestAttr("RequestBinding", TEST_REQUEST_BINDING))
        // then
        .andExpect(status().isOk())
        .andReturn();
    mockMvc.perform(asyncDispatch(getMvcResult))
        .andExpect(status().isOk())
        .andReturn();

    RecipientPageResponse<SmsRecipientResponse> result =
        objectMapper.readValue(
            getMvcResult.getResponse().getContentAsString(),
            objectMapper.getTypeFactory().constructParametricType(
                RecipientPageResponse.class,
                SmsRecipientResponse.class
            )
        );

    assertThat(result).isNotNull();
    assertThat(result.recipients()).isNotEmpty();
    assertThat(result.recipients()).hasSizeLessThanOrEqualTo(100);
    for (int index = 0; index < result.recipients().size(); index++) {
      int expectedRowNumber = result.page() * result.size() + index + 1;
      assertThat(result.recipients().get(index).rowNumber()).isEqualTo(expectedRowNumber);
      assertThat(result.recipients().get(index).receiverNumber()).contains("*");
    }
    assertThat(result.parameterKeys()).isEqualTo(List.of("name", "company", "foo"));
    assertThat(result.totalItems()).isEqualTo(1200L);
    assertThat(result.page()).isEqualTo(0);
    assertThat(result.size()).isEqualTo(100);
  }
}