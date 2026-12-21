package com.hmg.notification.backends.kakaotalk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnCloudUploadTemplateImageResponse;
import com.hmg.notification.backends.kakaotalk.model.nhn.template.NhnTemplateImage;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties;
import com.hmg.notification.modules.csp.nhn.NhnCloudProperties.Endpoint;
import com.hmg.notification.modules.csp.nhn.model.NhnCloudAbstractResponse.NhnCloudResponseHeader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.client.RestTemplate;

class NhnKtbClientTest {

  private final RestTemplate ktbClient;
  private final RestTemplate ktbMultipartClient;
  private final NhnCloudProperties nhnCloudProperties;
  private final NhnKtbClient nhnKtbClient;

  public NhnKtbClientTest() {
    this.ktbClient = mock(RestTemplate.class);
    this.ktbMultipartClient = mock(RestTemplate.class);

    Map map = Map.of("ktb-upload-template-image", "/alimtalk/v2.3/appkeys/{appKey}/template-image");
    NhnCloudProperties.Endpoint endpoint = new Endpoint("https", "kakaotalk-bizmessage.api.nhncloudservice.com", "appKey", "secretKey", map);
    this.nhnCloudProperties = new NhnCloudProperties(endpoint, endpoint, "organizationId", "projectId");
    this.nhnKtbClient = new NhnKtbClient(ktbClient, ktbMultipartClient, nhnCloudProperties);
  }

  @Test
  void test_uploadTemplateImage() {
    final MockMultipartFile mockFile = new MockMultipartFile(
        "file",
        "test.txt",
        "text/plain",
        "hello world".getBytes(StandardCharsets.UTF_8)
    );
    final var kakaoImageName = "\"templateImageName";
    final var kakaoCdnImageUrl = "https://kakao.cdn.image.com";

    final NhnTemplateImage image = new NhnTemplateImage(kakaoImageName, kakaoCdnImageUrl);
    final NhnCloudUploadTemplateImageResponse response = new NhnCloudUploadTemplateImageResponse(image);
    response.setHeader(new NhnCloudResponseHeader(true, 0, ""));
    final ResponseEntity<NhnCloudUploadTemplateImageResponse> responseEntity = new ResponseEntity<>(response, HttpStatus.OK);

    when(ktbMultipartClient.exchange(anyString(),
        any(),
        any(),
        ArgumentMatchers.<ParameterizedTypeReference<NhnCloudUploadTemplateImageResponse>>any(),
        anyString()))
        .thenReturn(responseEntity);

    var nhnTemplateImage = nhnKtbClient.uploadTemplateImage(mockFile);

    assertEquals(kakaoImageName, nhnTemplateImage.templateImageName());
    assertEquals(kakaoCdnImageUrl, nhnTemplateImage.templateImageUrl());
  }
}