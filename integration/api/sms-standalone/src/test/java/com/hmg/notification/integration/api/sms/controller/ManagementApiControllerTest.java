package com.hmg.notification.integration.api.sms.controller;

import static org.hamcrest.core.Is.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.web.auth.config.WebMvcConfig;
import com.hmg.notification.base.web.auth.config.WebSecurityConfig;
import com.hmg.notification.base.web.auth.controller.CommonExceptionController;
import com.hmg.notification.base.web.auth.model.RequestBoundForApi;
import com.hmg.notification.integration.api.sms.interceptor.ApiKeyInterceptor;
import com.hmg.notification.integration.api.sms.model.communication.attachment.AttachmentWithIdResponse;
import com.hmg.notification.integration.api.sms.model.communication.template.TemplateResponse;
import com.hmg.notification.integration.api.sms.service.BulkSendApiService;
import com.hmg.notification.integration.api.sms.service.SmsApiService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockPart;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.unit.DataSize;


@Slf4j
@WebMvcTest(ManagementApiController.class)
@Import({WebSecurityConfig.class, ApiKeyInterceptor.class, WebMvcConfig.class, CommonExceptionController.class})
@ActiveProfiles("test")
class ManagementApiControllerTest {

  @MockitoBean
  private AdminService adminService;

  @MockitoBean
  private BulkSendApiService bulkSendApiService;

  @MockitoBean
  private SmsApiService smsApiService;

  @Autowired
  private MockMvc mockMvc;

  private static final UUID TEST_PRODUCT_ID = UUID.randomUUID();
  private static final UUID TEST_APPLICATION_ID = UUID.randomUUID();
  private static final String TEST_TEMPLATE_REGISTER_REQUEST = """ 
      {
        "name": "MMS 템플릿 예제",
          "title": "{{company}}에서 안내 문자 드립니다.",
          "description": "MMS 템플릿 설명",
          "body": "[첨부] 안녕하세요 {{name}}님. {{company}}입니다.",
          "type": "MMS"
      }
      """;

  private static RequestBoundForApi requestBinding() {
    return RequestBoundForApi.builder()
        .region(ApplicationRegion.KR)
        .productId(TEST_PRODUCT_ID)
        .applicationId(TEST_APPLICATION_ID)
        .build();
  }

  @BeforeEach
  void setUp() {
    when(adminService.validate(any(), any())).thenReturn(true);
  }

  @Test
  @DisplayName(value = "Register SMS(MMS) template with files; success")
  void registerMMSTemplate_success() throws Exception {
    // given
    var requestTemplateContent = TEST_TEMPLATE_REGISTER_REQUEST.getBytes(StandardCharsets.UTF_8);
    var requestFileName1 = "test1.jpg";
    var requestFileSize1 = DataSize.ofKilobytes(10).toBytes();
    var requestFileContent1 = new byte[(int) requestFileSize1];
    var requestFileName2 = "test2.jpeg";
    var requestFileSize2 = DataSize.ofKilobytes(20).toBytes();
    var requestFileContent2 = new byte[(int) requestFileSize2];

    var templateResponse = TemplateResponse.builder()
        .templateId(UUID.randomUUID().toString())
        .attachments(List.of(
            AttachmentWithIdResponse.builder().filename(requestFileName1).size(requestFileSize1).attachmentId(1).build(),
            AttachmentWithIdResponse.builder().filename(requestFileName2).size(requestFileSize2).attachmentId(2).build()
        ))
        .build();
    when(smsApiService.registerTemplate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyList()))
        .thenReturn(templateResponse);
    doNothing().when(smsApiService).refreshTemplateCache(any(), any());

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/rich")
                .part(new MockPart("body", null, requestTemplateContent, MediaType.APPLICATION_JSON))
                .part(new MockPart("files", requestFileName1, requestFileContent1))
                .part(new MockPart("files", requestFileName2, requestFileContent2))
                .requestAttr("RequestBinding", requestBinding())
        )
        // then
        .andExpectAll(
            status().isOk(),
            content().contentType(MediaType.APPLICATION_JSON),
            jsonPath("$.attachments[0].attachmentId", is(1)),
            jsonPath("$.attachments[1].attachmentId", is(2))
        );
    verify(smsApiService).registerTemplate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyList());
    verify(smsApiService).refreshTemplateCache(any(), any());
  }

  @Test
  @DisplayName(value = "Register SMS(MMS) template with files; single file size exceeded")
  void registerMMSTemplate_SingleFileSize_Exceeded() throws Exception {
    // given
    var requestTemplateContent = TEST_TEMPLATE_REGISTER_REQUEST.getBytes(StandardCharsets.UTF_8);
    var requestFileName1 = "this1.jpg";
    var requestFileSize1 = DataSize.ofKilobytes(300).toBytes() + 1;
    var requestFileContent1 = new byte[(int) requestFileSize1];

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/rich")
                .part(new MockPart("body", null, requestTemplateContent, MediaType.APPLICATION_JSON))
                .part(new MockPart("files", requestFileName1, requestFileContent1))
                .requestAttr("RequestBinding", requestBinding())
        )
        // then
        .andExpectAll(
            status().isBadRequest(),
            content().contentType(MediaType.APPLICATION_JSON),
            jsonPath("$.resultCode", is(ErrorType.SMS_ATTACHMENTS_FILE_SIZE_EXCEEDED_ERROR.getResponseCode()))
        );
    verify(smsApiService, times(0)).registerTemplate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyList());
    verify(smsApiService, times(0)).refreshTemplateCache(any(), any());
  }

  @Test
  @DisplayName(value = "Register SMS(MMS) template with files; total file size exceeded")
  void registerMMSTemplate_TotalFileSize_Exceeded() throws Exception {
    // given
    var requestTemplateContent = TEST_TEMPLATE_REGISTER_REQUEST.getBytes(StandardCharsets.UTF_8);
    var requestFileName1 = "this1.jpg";
    var requestFileSize1 = DataSize.ofKilobytes(300).toBytes();
    var requestFileContent1 = new byte[(int) requestFileSize1];

    var requestFileName2 = "this2.jpg";
    var requestFileSize2 = DataSize.ofKilobytes(300).toBytes();
    var requestFileContent2 = new byte[(int) requestFileSize2];

    var requestFileName3 = "this3.jpg";
    var requestFileSize3 = DataSize.ofKilobytes(300).toBytes();
    var requestFileContent3 = new byte[(int) requestFileSize3];

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/rich")
                .part(new MockPart("body", null, requestTemplateContent, MediaType.APPLICATION_JSON))
                .part(new MockPart("files", requestFileName1, requestFileContent1))
                .part(new MockPart("files", requestFileName2, requestFileContent2))
                .part(new MockPart("files", requestFileName3, requestFileContent3))
                .requestAttr("RequestBinding", requestBinding())
        )
        // then
        .andExpectAll(
            status().isBadRequest(),
            content().contentType(MediaType.APPLICATION_JSON),
            jsonPath("$.resultCode", is(ErrorType.SMS_ATTACHMENTS_FILE_TOTAL_SIZE_EXCEEDED_ERROR.getResponseCode()))
        );
    verify(smsApiService, times(0)).registerTemplate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyList());
    verify(smsApiService, times(0)).refreshTemplateCache(any(), any());
  }

  @Test
  @DisplayName(value = "Register SMS(MMS) template with files; file count exceeded")
  void registerMMSTemplate_FileCount_Exceeded() throws Exception {
    // given
    var requestTemplateContent = TEST_TEMPLATE_REGISTER_REQUEST.getBytes(StandardCharsets.UTF_8);
    var requestFileName1 = "this1.jpg";
    var requestFileSize1 = DataSize.ofKilobytes(10).toBytes();
    var requestFileContent1 = new byte[(int) requestFileSize1];

    var requestFileName2 = "this2.jpg";
    var requestFileSize2 = DataSize.ofKilobytes(10).toBytes();
    var requestFileContent2 = new byte[(int) requestFileSize2];

    var requestFileName3 = "this3.jpg";
    var requestFileSize3 = DataSize.ofKilobytes(10).toBytes();
    var requestFileContent3 = new byte[(int) requestFileSize3];

    var requestFileName4 = "this4.jpg";
    var requestFileSize4 = DataSize.ofKilobytes(10).toBytes();
    var requestFileContent4 = new byte[(int) requestFileSize4];

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/rich")
                .part(new MockPart("body", null, requestTemplateContent, MediaType.APPLICATION_JSON))
                .part(new MockPart("files", requestFileName1, requestFileContent1))
                .part(new MockPart("files", requestFileName2, requestFileContent2))
                .part(new MockPart("files", requestFileName3, requestFileContent3))
                .part(new MockPart("files", requestFileName4, requestFileContent3))
                .requestAttr("RequestBinding", requestBinding())
        )
        // then
        .andExpectAll(
            status().isBadRequest(),
            content().contentType(MediaType.APPLICATION_JSON),
            jsonPath("$.resultCode", is(ErrorType.SMS_ATTACHMENTS_FILE_COUNT_EXCEEDED_ERROR.getResponseCode()))
        );
    verify(smsApiService, times(0)).registerTemplate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyList());
    verify(smsApiService, times(0)).refreshTemplateCache(any(), any());
  }

  @Test
  @DisplayName(value = "Register SMS(MMS) template with files; file name exceeded")
  void registerMMSTemplate_FileName_Exceeded() throws Exception {
    // given
    var requestTemplateContent = TEST_TEMPLATE_REGISTER_REQUEST.getBytes(StandardCharsets.UTF_8);
    var requestFileName1 = "this_is_46_byte_image_filename_이름이길다.jpeg";
    var requestFileSize1 = DataSize.ofKilobytes(10).toBytes();
    var requestFileContent1 = new byte[(int) requestFileSize1];

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/rich")
                .part(new MockPart("body", null, requestTemplateContent, MediaType.APPLICATION_JSON))
                .part(new MockPart("files", requestFileName1, requestFileContent1))
                .requestAttr("RequestBinding", requestBinding())
        )
        // then
        .andExpectAll(
            status().isBadRequest(),
            content().contentType(MediaType.APPLICATION_JSON),
            jsonPath("$.resultCode", is(ErrorType.SMS_ATTACHMENTS_FILE_NAME_LENGTH_EXCEEDED_ERROR.getResponseCode()))
        );
    verify(smsApiService, times(0)).registerTemplate(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyList());
    verify(smsApiService, times(0)).refreshTemplateCache(any(), any());
  }

  @Test
  @DisplayName("sendSingleWithAttachments; success - calls sendSingleWithAttachments with file")
  void sendSingleWithAttachments_success() throws Exception {
    // given
    var templateId = UUID.randomUUID().toString();
    var recipientJson = """
        {"receiverNumber":"01011112222"}
        """;
    var fileContent = new byte[1024];
    var sendResponse = com.hmg.notification.integration.api.sms.model.communication.send.SendSingleResponse.builder()
        .build();
    when(smsApiService.sendSingle(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
        .thenReturn(sendResponse);

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/{templateId}/send/attachments", templateId)
                .part(new MockPart("recipient", null, recipientJson.getBytes(StandardCharsets.UTF_8), MediaType.APPLICATION_JSON))
                .part(new MockPart("attachments", "test.jpg", fileContent, MediaType.IMAGE_JPEG))
                .header("X-Hmg-Notification-Api-Key", "test-key")
                .header("X-Hmg-Notification-Product-Id", TEST_PRODUCT_ID.toString())
                .requestAttr("RequestBinding", requestBinding()))
        // then
        .andExpect(status().isOk());

    verify(smsApiService, times(1)).sendSingle(
        any(), any(), any(), any(), any(), any(), any(), any(), any(),
        anyList());
  }

  @Test
  @DisplayName("sendSingleWithAttachments; fail - too many files returns 400")
  void sendSingleWithAttachments_tooManyFiles_returns400() throws Exception {
    // given
    var templateId = UUID.randomUUID().toString();
    var recipientJson = """
        {"receiverNumber":"01011112222"}
        """;
    var fileContent = new byte[100];

    // when
    mockMvc.perform(
            multipart(HttpMethod.POST, "/api/v1/sms/templates/{templateId}/send/attachments", templateId)
                .part(new MockPart("recipient", null, recipientJson.getBytes(StandardCharsets.UTF_8), MediaType.APPLICATION_JSON))
                .part(new MockPart("attachments", "a.jpg", fileContent, MediaType.IMAGE_JPEG))
                .part(new MockPart("attachments", "b.jpg", fileContent, MediaType.IMAGE_JPEG))
                .part(new MockPart("attachments", "c.jpg", fileContent, MediaType.IMAGE_JPEG))
                .part(new MockPart("attachments", "d.jpg", fileContent, MediaType.IMAGE_JPEG))
                .header("X-Hmg-Notification-Api-Key", "test-key")
                .header("X-Hmg-Notification-Product-Id", TEST_PRODUCT_ID.toString())
                .requestAttr("RequestBinding", requestBinding()))
        // then
        .andExpect(status().isBadRequest());

    verify(smsApiService, times(0)).sendSingle(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
  }
}