package com.hmg.notification.backends.kakaotalk;

import com.hmg.notification.backends.kakaotalk.model.nhn.send.NhnCloudSendRawMessageResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageRequest;
import com.hmg.notification.backends.kakaotalk.model.nhn.send.SendRawMessageResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnCloudGetTemplateResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnCloudTemplateCategoryResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnCloudUploadTemplateImageResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnTemplateDetail;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnTemplateImage;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.RegisterKakaotalkTemplateRequest;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.TemplateCategory;
import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationType;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.error.KakaotalkException;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudHeaderOnlyResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Component
public class NhnKtbClient {

  private static final ParameterizedTypeReference<NhnCloudHeaderOnlyResponse>
      REGISTER_TEMPLATE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {
  };
  protected static final ParameterizedTypeReference<NhnCloudSendRawMessageResponse>
      SEND_RAW_MESSAGE_RESPONSE_PARAMETERIZED_TYPE = new ParameterizedTypeReference<>() {
  };
  protected static final ParameterizedTypeReference<NhnCloudTemplateCategoryResponse>
      TEMPLATE_CATEGORY_RESPONSE_PARAMETERIZED_TYPE = new ParameterizedTypeReference<>() {
  };
  protected static final ParameterizedTypeReference<NhnCloudGetTemplateResponse>
      GET_TEMPLATE_DETAIL_RESPONSE_PARAMETERIZED_TYPE = new ParameterizedTypeReference<>() {
  };
  protected static final ParameterizedTypeReference<NhnCloudUploadTemplateImageResponse>
      UPLOAD_TEMPLATE_IMAGE_RESPONSE_PARAMETERIZED_TYPE = new ParameterizedTypeReference<>() {
  };
  private static final ParameterizedTypeReference<NhnCloudHeaderOnlyResponse>
      HEADER_ONLY_RESPONSE_PARAMETERIZED_TYPE_REFERENCE = new ParameterizedTypeReference<>() {
  };
  protected final RestTemplate ktbClient;
  protected final RestTemplate ktbMultipartClient;
  protected final NhnCloudProperties.Endpoint endpoint;
  private final String appKey;

  public NhnKtbClient(
      @Qualifier("nhnCloudKtbTemplate") @NonNull RestTemplate ktbClient,
      @Qualifier("nhnCloudKtbMultipartTemplate") @NonNull RestTemplate ktbMultipartClient,
      @NonNull NhnCloudProperties properties) {
    this.ktbClient = ktbClient;
    this.ktbMultipartClient = ktbMultipartClient;
    this.endpoint = properties.ktb();
    this.appKey = properties.ktb().appKey();
  }

  public void registerTemplate(
      String senderKey,
      RegisterKakaotalkTemplateRequest registerTemplateRequest) {
    var request = new HttpEntity<>(registerTemplateRequest);
    var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_REGISTER_TEMPLATE),
        HttpMethod.POST,
        request,
        REGISTER_TEMPLATE_RESPONSE_TYPE,
        appKey,
        senderKey
    );
    NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.KAKAOTALK);
  }

  public SendRawMessageResponse send(SendRawMessageRequest sendRawMessageRequest) {
    var request = new HttpEntity<>(sendRawMessageRequest);
    var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_SEND_ALIMTALK_RAW_MESSAGE),
        HttpMethod.POST,
        request,
        SEND_RAW_MESSAGE_RESPONSE_PARAMETERIZED_TYPE,
        appKey
    );
    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.KAKAOTALK);
  }

  public List<TemplateCategory> getTemplateCategories() {
    var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_TEMPLATE_CATEGORY_CODE),
        HttpMethod.GET,
        null,
        TEMPLATE_CATEGORY_RESPONSE_PARAMETERIZED_TYPE,
        appKey
    );

    return Optional.ofNullable(response.getBody())
        .map(NhnCloudTemplateCategoryResponse::getCategories)
        .orElse(Collections.emptyList());
  }

  public NhnTemplateDetail getTemplate(String senderKey, String templateCode) {
    var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_GET_TEMPLATE_DETAIL),
        HttpMethod.GET,
        null,
        GET_TEMPLATE_DETAIL_RESPONSE_PARAMETERIZED_TYPE,
        appKey,
        senderKey,
        templateCode
    );

    return NhnCloudAbstractResponse.checkAndReturn(response);
  }

  public void deleteTemplate(String senderKey, String templateCode) {
    var response = ktbClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_GET_TEMPLATE_DETAIL),
        HttpMethod.DELETE,
        null,
        HEADER_ONLY_RESPONSE_PARAMETERIZED_TYPE_REFERENCE,
        appKey,
        senderKey,
        templateCode
    );

    NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.KAKAOTALK);
  }

  public NhnTemplateImage uploadTemplateImage(final MultipartFile multipartFile) {
    final InputStreamResource resource = getInputStreamResource(multipartFile);

    final MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", resource);

    final HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body);

    var response = ktbMultipartClient.exchange(
        endpoint.getUrl(NhnCloudProperties.KTB_UPLOAD_TEMPLATE_IMAGE),
        HttpMethod.POST,
        requestEntity,
        UPLOAD_TEMPLATE_IMAGE_RESPONSE_PARAMETERIZED_TYPE,
        appKey);

    return NhnCloudAbstractResponse.checkAndReturn(response, ApplicationType.KAKAOTALK);
  }

  private InputStreamResource getInputStreamResource(MultipartFile multipartFile) {
    try {
      return new InputStreamResource(multipartFile.getInputStream()) {
        @Override
        public String getFilename() {
          return multipartFile.getOriginalFilename();
        }

        @Override
        public long contentLength() {
          return multipartFile.getSize();
        }
      };
    } catch (IOException e) {
      throw KakaotalkException.of("Reading multipart inputStream failed. fileName=" + multipartFile.getOriginalFilename(),
          ErrorType.KAKAOTALK_TEMPLATE_ATTACHMENT_READ_ERROR);
    }
  }
}
