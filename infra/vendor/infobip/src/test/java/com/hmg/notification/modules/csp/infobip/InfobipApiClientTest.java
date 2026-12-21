package com.hmg.notification.modules.csp.infobip;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsContentType;
import com.hmg.notification.base.common.dto.rcs.enumerate.RcsRecordStatusType;
import com.hmg.notification.base.common.dto.rcs.model.template.RcsContent;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateCategory;
import com.hmg.notification.base.common.dto.whatsapp.enumerate.WhatsAppTemplateLanguage;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.InfobipException;
import com.hmg.notification.base.common.error.RcsException;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateBody;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateButton;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateFooter;
import com.hmg.notification.modules.csp.infobip.model.WhatsAppTemplateStructure;
import com.infobip.ApiException;
import com.infobip.ApiExceptionDetails;
import com.infobip.api.RcsApi;
import com.infobip.api.WhatsAppApi;
import com.infobip.model.MessageResponseDetails;
import com.infobip.model.MessageStatus;
import com.infobip.model.WhatsAppAuthenticationTemplatePublicApiRequest;
import com.infobip.model.WhatsAppCategory;
import com.infobip.model.WhatsAppDefaultMarketingTemplateApiResponse;
import com.infobip.model.WhatsAppTemplatePublicApiRequest;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.ObjectMapper;

class InfobipApiClientTest {

    private final InfobipApiFactory infobipApiFactory;
    private final WhatsAppApi whatsAppApi;
    private final RcsApi rcsApi;
    private final InfobipApiClient infobipApiClient;

    private static final String CREDENTIAL_KEY = "credentialKey";
    private static final String SENDER = "sender";
    private static final String CATEGORY = WhatsAppTemplateCategory.MARKETING.name();
    private static final String NAME = "name";
    private static final String LANGUAGE = WhatsAppTemplateLanguage.KO.code();
    private static final String VENDOR_TEMPLATE_ID = "12345";
    private static final String RECIPIENT = "821012345678";
    private static final String BULK_ID = "bulk-123";
    private static final String MESSAGE_ID = "msg-456";

    public InfobipApiClientTest() {
        this.infobipApiFactory = mock(InfobipApiFactory.class);
        this.whatsAppApi = mock(WhatsAppApi.class);
        this.rcsApi = mock(RcsApi.class, RETURNS_DEEP_STUBS);

        this.infobipApiClient = new InfobipApiClient(infobipApiFactory, new ObjectMapper());

        when(infobipApiFactory.getWhatsappClient(CREDENTIAL_KEY)).thenReturn(whatsAppApi);
        when(infobipApiFactory.getRcsClient(CREDENTIAL_KEY)).thenReturn(rcsApi);
    }

    @Test
    @DisplayName("Create WhatsApp template; success")
    void createWhatsAppTemplate_Success() throws ApiException {
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .text("{1}")
                .examples(List.of("1"))
                .build())
            .build();
        var templateCreateRequest = mock(WhatsAppApi.CreateWhatsAppTemplateRequest.class);
        var response = new WhatsAppDefaultMarketingTemplateApiResponse();

        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(templateCreateRequest);
        when(templateCreateRequest.execute()).thenReturn(response);

        infobipApiClient.createWhatsAppTemplate(SENDER, CREDENTIAL_KEY, CATEGORY, NAME, LANGUAGE, structure);

        verify(whatsAppApi, times(1)).createWhatsAppTemplate(eq(SENDER), any());
        verify(templateCreateRequest, times(1)).execute();
    }

    @Test
    @DisplayName("Create WhatsApp template; failure")
    void createWhatsAppTemplate_Failure() throws ApiException {
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .text("{1}")
                .examples(List.of("1"))
                .build())
            .build();
        var templateCreateRequest = mock(WhatsAppApi.CreateWhatsAppTemplateRequest.class);
        var exceptionDetails = new ApiExceptionDetails();
        exceptionDetails.setDescription("Template creation or modification for this sender is forbidden");

        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(templateCreateRequest);
        when(templateCreateRequest.execute()).thenThrow(ApiException.builder()
            .withDetails(exceptionDetails)
            .build());

        var exception = Assertions.assertThrows(InfobipException.class, () -> infobipApiClient.createWhatsAppTemplate(SENDER, CREDENTIAL_KEY, CATEGORY, NAME, LANGUAGE, structure));

        Assertions.assertEquals(ErrorType.WHATSAPP_COMMON_VENDOR_FAILED, exception.getErrorType());
    }

    @Test
    @DisplayName("Create WhatsApp Authentication template; success - structure must not be null")
    void createWhatsAppTemplate_Authentication_Success() throws ApiException {
        // given
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .addSecurityRecommendation(true)
                .build())
            .footer(WhatsAppTemplateFooter.builder()
                .codeExpirationMinutes(15)
                .build())
            .buttons(List.of(WhatsAppTemplateButton.builder()
                .otpType("COPY_CODE")
                .text("Copy Code test")
                .build()))
            .build();
        var templateCreateRequest = mock(WhatsAppApi.CreateWhatsAppTemplateRequest.class);
        var response = new WhatsAppDefaultMarketingTemplateApiResponse();

        when(whatsAppApi.createWhatsAppTemplate(eq(SENDER), any())).thenReturn(templateCreateRequest);
        when(templateCreateRequest.execute()).thenReturn(response);

        // when
        infobipApiClient.createWhatsAppTemplate(SENDER, CREDENTIAL_KEY, WhatsAppCategory.AUTHENTICATION.getValue(), NAME, LANGUAGE, structure);

        // then: structure must not be null — regression test for fluent chain type-loss bug
        var captor = ArgumentCaptor.forClass(WhatsAppTemplatePublicApiRequest.class);
        verify(whatsAppApi, times(1)).createWhatsAppTemplate(eq(SENDER), captor.capture());
        var capturedRequest = (WhatsAppAuthenticationTemplatePublicApiRequest) captor.getValue();
        assertNotNull(capturedRequest.getStructure());
    }

    @Test
    @DisplayName("Edit WhatsApp template; success")
    void editWhatsappTemplate_Success() throws ApiException {
        final var structure = WhatsAppTemplateStructure.builder()
            .body(WhatsAppTemplateBody.builder()
                .text("{1}")
                .examples(List.of("1"))
                .build())
            .build();
        var templateEditRequest = mock(WhatsAppApi.EditWhatsappTemplateRequest.class);
        var response = new WhatsAppDefaultMarketingTemplateApiResponse();

        when(whatsAppApi.editWhatsappTemplate(eq(SENDER), eq(VENDOR_TEMPLATE_ID), any())).thenReturn(templateEditRequest);
        when(templateEditRequest.execute()).thenReturn(response);

        infobipApiClient.editWhatsappTemplate(SENDER, CREDENTIAL_KEY, VENDOR_TEMPLATE_ID, CATEGORY, structure);

        verify(whatsAppApi, times(1)).editWhatsappTemplate(eq(SENDER), eq(VENDOR_TEMPLATE_ID), any());
        verify(templateEditRequest, times(1)).execute();
    }

    @Test
    @DisplayName("Get WhatsApp template; success")
    void getWhatsappTemplate_Success() throws ApiException {
        var templateGetRequest = mock(WhatsAppApi.GetWhatsappTemplateRequest.class);
        var response = new WhatsAppDefaultMarketingTemplateApiResponse();

        when(whatsAppApi.getWhatsappTemplate(SENDER, VENDOR_TEMPLATE_ID)).thenReturn(templateGetRequest);
        when(templateGetRequest.execute()).thenReturn(response);

        infobipApiClient.getWhatsAppTemplate(SENDER, CREDENTIAL_KEY, VENDOR_TEMPLATE_ID);

        verify(whatsAppApi, times(1)).getWhatsappTemplate(SENDER, VENDOR_TEMPLATE_ID);
        verify(templateGetRequest, times(1)).execute();
    }

    @Test
    @DisplayName("Delete WhatsApp template; success")
    void deleteWhatsAppTemplate_Success() throws ApiException {
        var templateDeleteRequest = mock(WhatsAppApi.DeleteWhatsAppTemplateRequest.class);

        when(whatsAppApi.deleteWhatsAppTemplate(SENDER, NAME)).thenReturn(templateDeleteRequest);

        infobipApiClient.deleteWhatsAppTemplate(SENDER, CREDENTIAL_KEY, NAME);

        verify(whatsAppApi, times(1)).deleteWhatsAppTemplate(SENDER, NAME);
        verify(templateDeleteRequest, times(1)).execute();
    }

    @Test
    @DisplayName("Send RCS message; success - REQUEST_SUBMITTED 상태 반환")
    void sendRcsMessage_Success() throws ApiException {
        var messageDetails = mock(MessageResponseDetails.class);
        var messageStatus = mock(MessageStatus.class);

        when(rcsApi.sendRcsMessages(any()).execute().getBulkId()).thenReturn(BULK_ID);
        when(rcsApi.sendRcsMessages(any()).execute().getMessages()).thenReturn(List.of(messageDetails));
        when(messageDetails.getMessageId()).thenReturn(MESSAGE_ID);
        when(messageDetails.getStatus()).thenReturn(messageStatus);
        when(messageStatus.getGroupId()).thenReturn(1);  // PENDING group
        when(messageStatus.getId()).thenReturn(26);       // PENDING_ACCEPTED

        var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("Hello").build();

        var result = infobipApiClient.sendRcsMessage(CREDENTIAL_KEY, SENDER, content, RECIPIENT);

        Assertions.assertEquals(BULK_ID, result.bulkId());
        Assertions.assertEquals(MESSAGE_ID, result.vendorMessageId());
        Assertions.assertEquals(RcsRecordStatusType.REQUEST_SUBMITTED, result.status());
    }

    @Test
    @DisplayName("Send RCS message; failure - description + violations(property 포함) 에러 메시지 검증")
    void sendRcsMessage_Failure_WithViolations() throws ApiException {
        var violation = new ApiExceptionDetails.Violation();
        violation.setProperty("messages[0].to");
        violation.setViolation("must not be null");

        var exceptionDetails = new ApiExceptionDetails();
        exceptionDetails.setDescription("Request cannot be processed.");
        exceptionDetails.setViolations(List.of(violation));

        var apiException = ApiException.builder().withDetails(exceptionDetails).build();

        when(rcsApi.sendRcsMessages(any()).execute()).thenThrow(apiException);

        var content = RcsContent.builder().type(RcsContentType.TEXT.name()).text("Hello").build();

        var exception = Assertions.assertThrows(RcsException.class, () ->
            infobipApiClient.sendRcsMessage(CREDENTIAL_KEY, SENDER, content, RECIPIENT));

        Assertions.assertEquals(ErrorType.RCS_SEND_MESSAGE_VENDOR_FAILED, exception.getErrorType());
        Assertions.assertTrue(exception.getMessage().contains("Request cannot be processed."));
        Assertions.assertTrue(exception.getMessage().contains("messages[0].to: must not be null"));
    }
}