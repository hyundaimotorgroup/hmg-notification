package com.hmg.notification.base.domain.rcs.setting.webhook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.rcs.enumerate.RcsWebhookEventType;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.common.factory.RestTemplateFactory;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

class RcsWebhookServiceTest {

  private final RcsWebhookEndpointRepository repository;
  private final RestTemplateFactory restTemplateFactory;
  private final RestTemplate restTemplate;
  private final RcsWebhookService rcsWebhookService;
  private final RcsWebhookClient rcsWebhookClient;

  RcsWebhookServiceTest() {
    this.repository = mock(RcsWebhookEndpointRepository.class);
    this.restTemplateFactory = mock(RestTemplateFactory.class);
    this.restTemplate = mock(RestTemplate.class);
    this.rcsWebhookClient = mock(RcsWebhookClient.class);
    when(restTemplateFactory.create()).thenReturn(restTemplate);
    this.rcsWebhookService = new RcsWebhookService(repository, rcsWebhookClient);
  }

  private static final UUID PRODUCT_ID = UUID.randomUUID();
  private static final String HTTPS_URL = "https://example.com/webhook";

  // ─── register ────────────────────────────────────────────────────────────────

  @Test
  @DisplayName("register - 성공: HTTPS URL → 엔드포인트 등록")
  void register_Success() {
    // given
    when(restTemplate.postForEntity(anyString(), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.ok(null));
    final var savedEntity = mock(RcsWebhookEndpointEntity.class);
    when(repository.save(any())).thenReturn(savedEntity);

    // when
    final var result = rcsWebhookService.register(PRODUCT_ID, RcsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, HTTPS_URL);

    // then
    verify(repository).save(any());
    assertThat(result).isNotNull();
  }

  @Test
  @DisplayName("register - 실패: DB 저장 실패 → AdminException (WEBHOOK_REGISTERING_ENDPOINT_ERROR)")
  void register_Fail_PersistenceException() {
    // given
    when(restTemplate.postForEntity(anyString(), any(), eq(Void.class)))
        .thenReturn(ResponseEntity.ok(null));
    when(repository.save(any()))
        .thenThrow(new jakarta.persistence.PersistenceException("DB error"));

    // when & then
    assertThatThrownBy(() -> rcsWebhookService.register(PRODUCT_ID, RcsWebhookEventType.MESSAGE_DELIVERY_FEEDBACK, HTTPS_URL))
        .isInstanceOf(AdminException.class)
        .satisfies(ex -> assertThat(((AdminException) ex).getErrorType())
            .isEqualTo(ErrorType.WEBHOOK_REGISTERING_ENDPOINT_ERROR));
  }

  // ─── getAll ──────────────────────────────────────────────────────────────────

  @Test
  @DisplayName("getAll - 성공: 등록된 엔드포인트 목록 반환")
  void getAll_Success() {
    // given
    final var mockEntity = mock(RcsWebhookEndpointEntity.class);
    when(repository.findByProductId(PRODUCT_ID)).thenReturn(List.of(mockEntity));

    // when
    final var result = rcsWebhookService.getAll(PRODUCT_ID);

    // then
    assertThat(result).hasSize(1);
  }

  @Test
  @DisplayName("getAll - 성공: 엔드포인트 없음 → 빈 리스트 반환")
  void getAll_Empty() {
    // given
    when(repository.findByProductId(PRODUCT_ID)).thenReturn(Collections.emptyList());

    // when
    final var result = rcsWebhookService.getAll(PRODUCT_ID);

    // then
    assertThat(result).isEmpty();
  }

  // ─── delete ──────────────────────────────────────────────────────────────────

  @Test
  @DisplayName("delete - 성공: 엔드포인트 삭제")
  void delete_Success() {
    // given
    final Integer endpointId = 1;
    final var mockEntity = mock(RcsWebhookEndpointEntity.class);
    when(repository.findByIdAndProductId(endpointId, PRODUCT_ID)).thenReturn(mockEntity);

    // when
    rcsWebhookService.delete(PRODUCT_ID, endpointId);

    // then
    verify(repository).delete(mockEntity);
  }
}
