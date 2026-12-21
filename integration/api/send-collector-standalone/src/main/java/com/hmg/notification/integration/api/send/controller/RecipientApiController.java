package com.hmg.notification.integration.api.send.controller;

import com.hmg.notification.base.domain.send.excel.EmailReceiver;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import com.hmg.notification.base.domain.send.excel.PushReceiver;
import com.hmg.notification.base.domain.send.excel.SmsReceiver;
import com.hmg.notification.base.web.auth.apitype.ConsoleApi;
import com.hmg.notification.base.web.auth.config.HeaderConstants;
import com.hmg.notification.base.web.auth.model.RequestBinding;
import com.hmg.notification.integration.api.send.model.communication.FileRecipientGroupResponse;
import com.hmg.notification.integration.api.send.model.communication.recipient.EmailRecipientResponse;
import com.hmg.notification.integration.api.send.model.communication.recipient.PushRecipientResponse;
import com.hmg.notification.integration.api.send.model.communication.recipient.RecipientPageResponse;
import com.hmg.notification.integration.api.send.model.communication.recipient.RecipientsRequest;
import com.hmg.notification.integration.api.send.model.communication.recipient.SmsRecipientResponse;
import com.hmg.notification.integration.api.send.service.RecipientApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

@ConsoleApi
@RestController
@Tag(name = "bulk-send")
@RequestMapping("/api/v1")
@SecurityRequirements({
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_API_KEY_HEADER),
    @SecurityRequirement(name = HeaderConstants.X_HMG_NOTIFICATION_PRODUCT_ID_HEADER)})
public class RecipientApiController {

  public RecipientApiController(RecipientApiService recipientApiService) {
    this.recipientApiService = recipientApiService;
  }

  private final RecipientApiService recipientApiService;

  @Operation(summary = "Upload recipient Excel file")
  @PostMapping(value = "/sms/bulk-recipients", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Mono<FileRecipientGroupResponse> uploadSmsRecipients(
      @RequestPart(value = "file", required = false) final MultipartFile file,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    return recipientApiService.createRecipientGroupFromFile(file, ExcelReceiverType.SMS);
  }

  @Operation(summary = "Upload recipient Excel file")
  @PostMapping(value = "/email/bulk-recipients", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Mono<FileRecipientGroupResponse> uploadEmailRecipients(
      @RequestPart(value = "file", required = false) final MultipartFile file,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    return recipientApiService.createRecipientGroupFromFile(file, ExcelReceiverType.EMAIL);
  }

  @Operation(summary = "Upload recipient Excel file")
  @PostMapping(value = "/push/bulk-recipients", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Mono<FileRecipientGroupResponse> uploadPushRecipients(
      @RequestPart(value = "file", required = false) final MultipartFile file,
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding) {
    return recipientApiService.createRecipientGroupFromFile(file, ExcelReceiverType.PUSH);
  }

  @Operation(summary = "Get Email recipient page")
  @GetMapping(value = "/email/bulk-recipients")
  public Mono<RecipientPageResponse<EmailRecipientResponse>> getEmailRecipients(
      @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
      @Valid final RecipientsRequest searchRequest
  ) {
    final UUID groupId = UUID.fromString(searchRequest.groupId());
    final String receiverTypeKey = ExcelReceiverType.EMAIL.getKeyName();

    final var receiverPageMono =
        (searchRequest.rowNumber() != null)
        ? recipientApiService.getReceiverPageByRowNum(groupId, receiverTypeKey, searchRequest.size(), searchRequest.rowNumber())
        : recipientApiService.getReceiverPage(groupId, receiverTypeKey, searchRequest.page(), searchRequest.size());

    final var parameterKeysMono = recipientApiService.getParameterKeys(groupId, receiverTypeKey);
    return parameterKeysMono.flatMap( parameterKeys ->
        receiverPageMono.flatMap(
            receiverPage -> receiverPage.receiverFlux()
                .cast(EmailReceiver.class)
                .index((index, emailReceiver) -> {
                  int rowNumber = receiverPage.page() * receiverPage.size() + index.intValue() +  1;
                  return EmailRecipientResponse.from(emailReceiver, rowNumber);
                } )
                .collectList()
                .map(recipientResponse -> RecipientPageResponse.<EmailRecipientResponse>builder()
                    .recipients(recipientResponse)
                    .parameterKeys(parameterKeys)
                    .totalItems(receiverPage.totalCount())
                    .page(receiverPage.page())
                    .size(receiverPage.size())
                    .build())
        )
    );
  }

  @Operation(summary = "Get SMS recipient page")
  @GetMapping(value = "/sms/bulk-recipients")
  public Mono<RecipientPageResponse<SmsRecipientResponse>> getRecipients(
      @RequestAttribute("RequestBinding") @NotNull final RequestBinding requestBinding,
      @Valid final RecipientsRequest searchRequest) {
    final UUID groupId = UUID.fromString(searchRequest.groupId());
    final String receiverTypeKey = ExcelReceiverType.SMS.getKeyName();

    final var receiverPageMono =
        (searchRequest.rowNumber() != null)
            ? recipientApiService.getReceiverPageByRowNum(groupId, receiverTypeKey, searchRequest.size(), searchRequest.rowNumber())
            : recipientApiService.getReceiverPage(groupId, receiverTypeKey, searchRequest.page(), searchRequest.size());

    final var parameterKeysMono = recipientApiService.getParameterKeys(groupId, receiverTypeKey);
    return parameterKeysMono.flatMap(parameterKeys ->
        receiverPageMono.flatMap(receiverPage ->
            receiverPage.receiverFlux()
                .cast(SmsReceiver.class)
                .index((index, smsReceiver) -> {
                  int rowNumber = receiverPage.page() * receiverPage.size() + index.intValue() + 1;
                  return SmsRecipientResponse.from(smsReceiver, rowNumber);
                })
                .collectList()
                .map(recipientResponses ->
                    RecipientPageResponse.<SmsRecipientResponse>builder()
                        .recipients(recipientResponses)
                        .parameterKeys(parameterKeys)
                        .totalItems(receiverPage.totalCount())
                        .page(receiverPage.page())
                        .size(receiverPage.size())
                        .build())));
  }

  @Operation(summary = "Get Push recipient page")
  @GetMapping(value = "/push/bulk-recipients")
  public Mono<RecipientPageResponse<PushRecipientResponse>> getPushRecipients(
    @RequestAttribute("RequestBinding") final RequestBinding requestBinding,
    @Valid final RecipientsRequest searchRequest
  ) {
    final UUID groupId = UUID.fromString(searchRequest.groupId());
    final String receiverTypeKey = ExcelReceiverType.PUSH.getKeyName();

    final var receiverPageMono =
        (searchRequest.rowNumber() != null)
          ? recipientApiService.getReceiverPageByRowNum(groupId, receiverTypeKey, searchRequest.size(),
            searchRequest.rowNumber())
            : recipientApiService.getReceiverPage(groupId, receiverTypeKey, searchRequest.page(), searchRequest.size());

    final var parameterKeysMono = recipientApiService.getParameterKeys(groupId, receiverTypeKey);
    return parameterKeysMono.flatMap(parameterKeys ->
        receiverPageMono.flatMap(receiverPage ->
            receiverPage.receiverFlux()
                .cast(PushReceiver.class)
                .index((index, pushReceiver) -> {
                  int rowNumber = receiverPage.page() * receiverPage.size() + index.intValue() + 1;
                  return PushRecipientResponse.from(pushReceiver, rowNumber);
                })
                .collectList()
                .map(recipientResponses ->
                    RecipientPageResponse.<PushRecipientResponse>builder()
                        .recipients(recipientResponses)
                        .parameterKeys(parameterKeys)
                        .totalItems(receiverPage.totalCount())
                        .page(receiverPage.page())
                        .size(receiverPage.size())
                        .build())));
  }
}
