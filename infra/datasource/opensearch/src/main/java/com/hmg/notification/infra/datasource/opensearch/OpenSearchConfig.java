package com.hmg.notification.infra.datasource.opensearch;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.opensearch.client.RestClient;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.transport.rest_client.RestClientTransport;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({OpenSearchProperties.class})
public class OpenSearchConfig {

  @Bean("openSearchObjectMapper")
  public ObjectMapper openSearchObjectMapper() {
    return new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
  }

  @Bean("openSearchClient")
  public OpenSearchClient openSearchClient(
      final OpenSearchProperties openSearchProperties,
      @Qualifier("openSearchObjectMapper") final ObjectMapper objectMapper) {
    final var httpHost = new HttpHost(
        openSearchProperties.domain(),
        openSearchProperties.port(),
        openSearchProperties.scheme());
    final var basicAuthProvider = new BasicCredentialsProvider();
    basicAuthProvider.setCredentials(
        new AuthScope(httpHost),
        new UsernamePasswordCredentials(
            openSearchProperties.username(),
            openSearchProperties.password()));

    final var restClient = RestClient.builder(httpHost)
        .setHttpClientConfigCallback(
            httpClientBuilder -> httpClientBuilder.setDefaultCredentialsProvider(basicAuthProvider))
        .build();
    final var jsonMapper = new JacksonJsonpMapper(objectMapper);

    final var transport = new RestClientTransport(restClient, jsonMapper);
    return new OpenSearchClient(transport);
  }
}
