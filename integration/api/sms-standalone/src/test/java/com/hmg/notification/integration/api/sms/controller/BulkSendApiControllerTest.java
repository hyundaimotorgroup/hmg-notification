package com.hmg.notification.integration.api.sms.controller;

import static org.hamcrest.core.Is.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hmg.notification.backends.admin.AdminService;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.web.auth.config.WebSecurityConfig;
import com.hmg.notification.base.web.auth.model.RequestBoundForApi;
import com.hmg.notification.integration.api.sms.interceptor.ApiKeyInterceptor;
import com.hmg.notification.integration.api.sms.model.communication.record.RecordEntryResponse;
import com.hmg.notification.integration.api.sms.service.BulkSendApiService;
import com.hmg.notification.integration.api.sms.service.SmsApiService;
import java.time.ZonedDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


@Slf4j
@WebMvcTest(BulkSendApiController.class)
@Import({WebSecurityConfig.class, ApiKeyInterceptor.class})
@ActiveProfiles("test")
class BulkSendApiControllerTest {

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
  @DisplayName(value = "Stop SMS bulk request; Success")
  void stopBulkRequest() throws Exception {
    // given
    var now = ZonedDateTime.now();
    var recordId = UUID.randomUUID().toString();
    when(bulkSendApiService.closeRequest(any(), any(), any()))
        .thenReturn(
            RecordEntryResponse.builder()
                .recordId(recordId)
                .requestClosedAt(now)
                .submitClosedAt(now)
                .build()
        );
    var requestBody = "{\"recordId\":\"bf02eb62-c652-4b3c-992c-2bdbdf9bba95\"}";

    // when
    mockMvc.perform(
            patch("/api/v1/sms/bulk-send/stop")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .requestAttr("RequestBinding", requestBinding())
        )
        // then
        .andExpectAll(
            status().isOk(),
            content().contentType(MediaType.APPLICATION_JSON),
            jsonPath("$.recordId", is(recordId)),
            jsonPath("$.requestClosedAt").isNotEmpty(),
            jsonPath("$.submitClosedAt").isNotEmpty()
        );
  }
}