package com.hmg.notification.modules.csp.aws;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.env.OriginTrackedMapPropertySource;
import org.springframework.boot.origin.OriginTrackedValue;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;

@Slf4j
@Component
@Profile("!test")
public class SecretPropertySourceConfigurer implements BeanFactoryPostProcessor, EnvironmentAware {

  private Environment environment;

  private static final TypeReference<Map<String, String>> MAP_TYPE_REFERENCE = new TypeReference<>() {
  };
  private static final ObjectMapper objectMapper = new ObjectMapper();

  private static final String SECRET_PROPERTY_PLACEHOLDER = "<secret>";

  @Override
  public void setEnvironment(@NonNull Environment environment) {
    this.environment = environment;
  }

  @Override
  public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory)
      throws BeansException {
    var configSecretName = beanFactory.getBean(AwsProperties.class).configSecretName();
    if (configSecretName == null) {
      log.debug("No Secrets Store specified to resolve secret properties. Skipping...");
      return;
    }
    var secretsManagerClient = beanFactory.getBean(SecretsManagerClient.class);
    log.debug("Fetching secrets from Secrets Store. configSecretName={}", configSecretName);
    var configSecretResponse = secretsManagerClient.getSecretValue(
        GetSecretValueRequest.builder()
            .secretId(configSecretName)
            .build());
    try {
      var secretPropertyMap =
          objectMapper.readValue(configSecretResponse.secretString(), MAP_TYPE_REFERENCE);
      var propertySources = ((ConfigurableEnvironment) environment).getPropertySources();
      propertySources.stream()
          .filter(propertySource -> propertySource instanceof OriginTrackedMapPropertySource)
          .map(propertySource ->
              resolveSecretProperty(
                  (OriginTrackedMapPropertySource) propertySource, secretPropertyMap))
          .toList()
          .forEach(resolvedPropertySource ->
              propertySources.replace(resolvedPropertySource.getName(), resolvedPropertySource));
    } catch (Exception e) {
      throw new IllegalStateException("Failed to modify property source", e);
    }
  }

  private static OriginTrackedMapPropertySource resolveSecretProperty(
      OriginTrackedMapPropertySource propertySource, Map<String, String> secretPropertyMap) {
    var resolvedSource = propertySource.getSource().entrySet().stream()
        .map(sourceEntry -> {
          if (sourceEntry.getValue() instanceof OriginTrackedValue
              && ((OriginTrackedValue) sourceEntry.getValue()).getValue()
              .equals(SECRET_PROPERTY_PLACEHOLDER)) {
            var secretValue =
                OriginTrackedValue.of(secretPropertyMap.get(sourceEntry.getKey()),
                    ((OriginTrackedValue) sourceEntry.getValue()).getOrigin());
            if (secretValue == null) {
              throw new IllegalArgumentException(
                  sourceEntry.getKey() + " not found in secrets map");
            }
            return Map.entry(sourceEntry.getKey(), secretValue);
          }
          return sourceEntry;
        })
        .collect(Collectors.toUnmodifiableMap(Entry::getKey, Entry::getValue));
    return new OriginTrackedMapPropertySource(
        propertySource.getName(),
        resolvedSource, // replace source only
        propertySource.isImmutable());
  }
}