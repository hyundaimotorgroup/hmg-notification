package com.hmg.notification.modules.csp.infobip;

import tools.jackson.core.type.TypeReference;
import com.hmg.notification.modules.csp.aws.SecretProperties;
import com.infobip.ApiClient;
import com.infobip.ApiKey;
import com.infobip.BaseUrl;
import com.infobip.api.RcsApi;
import com.infobip.api.WhatsAppApi;
import io.micrometer.common.util.StringUtils;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InfobipApiFactory {

  private static final TypeReference<InfobipApiCredential> INFOBIP_API_CREDENTIAL_TYPE_REFERENCE = new TypeReference<>() {
  };
  private static final String INFOBIP_CREDENTIAL_KEY = "infobip.credential.%s";

  private final SecretProperties secretProperties;
  private final ConcurrentMap<String, WhatsAppApi> clientCache = new ConcurrentHashMap<>();
  private final ConcurrentMap<String, RcsApi> rcsClientCache = new ConcurrentHashMap<>();

  public InfobipApiFactory(final SecretProperties secretProperties) {
    this.secretProperties = secretProperties;
  }

  public WhatsAppApi getWhatsappClient(final String credentialKey) {
    final String key = StringUtils.isBlank(credentialKey) ? Strings.EMPTY : credentialKey;

    var infobipApiCredential = getInfobipApiCredential(credentialKey);
    var apiClient = ApiClient.forApiKey(ApiKey.from(infobipApiCredential.apiKey()))
        .withBaseUrl(BaseUrl.from(infobipApiCredential.baseUrl()))
        .build();

    return clientCache.computeIfAbsent(
        key,
        payer -> new WhatsAppApi(apiClient));
  }

  public RcsApi getRcsClient(final String credentialKey) {
    final String key = StringUtils.isBlank(credentialKey) ? Strings.EMPTY : credentialKey;

    var infobipApiCredential = getInfobipApiCredential(credentialKey);
    var apiClient = ApiClient.forApiKey(ApiKey.from(infobipApiCredential.apiKey()))
        .withBaseUrl(BaseUrl.from(infobipApiCredential.baseUrl()))
        .build();

    return rcsClientCache.computeIfAbsent(
        key,
        payer -> new RcsApi(apiClient));
  }

  private InfobipApiCredential getInfobipApiCredential(final String credentialKey) {
    final String key = String.format(INFOBIP_CREDENTIAL_KEY, credentialKey);

    return secretProperties.getSecret(key, INFOBIP_API_CREDENTIAL_TYPE_REFERENCE);
  }
}
