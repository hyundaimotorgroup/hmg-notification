package com.hmg.notification.base.domain.admin.product;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.domain.admin.billings.BillingKeyEntity;
import com.hmg.notification.base.domain.admin.billings.BillingKeyRepository;
import com.hmg.notification.base.domain.admin.billings.BillingKeyService;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.AuditorAware;

class BillingServiceTest {

  private final BillingKeyService billingKeyService;
  private final BillingKeyRepository billingKeyRepository;
  private final AuditorAware<String> auditorAware;

  public BillingServiceTest() {
    this.auditorAware = mock(AuditorAware.class);
    this.billingKeyRepository = mock(BillingKeyRepository.class);
    this.billingKeyService = new BillingKeyService(auditorAware, billingKeyRepository);
  }

  @Test
  void test_duplicated_billingKey_register_failed() {

    final var productId = UUID.randomUUID();
    final var billingKeyId = UUID.randomUUID();
    final var billingKey = "billingKey";
    final var billingKeyResult = BillingKeyEntity.builder()
        .id(billingKeyId)
        .productId(productId)
        .billingKey(billingKey)
        .deleted(false)
        .build();

    // when
    when(billingKeyRepository.findByProductIdAndBillingKey(productId, billingKey)).thenReturn(billingKeyResult);

    // then
    Assertions.assertThatThrownBy(() -> billingKeyService.register(productId, billingKey, "description"))
        .isInstanceOf(AdminException.class);
  }

  @Test
  void test_too_many_billingKey_register_failed() {

    final var productId = UUID.randomUUID();
    final var billingKey = "billingKey";

    // when
    when(billingKeyRepository.findByProductIdAndBillingKey(productId, billingKey)).thenReturn(null);
    when(billingKeyRepository.countByProductIdAndDeleted(productId, false)).thenReturn(30);

    // then
    Assertions.assertThatThrownBy(() -> billingKeyService.register(productId, billingKey, "description"))
        .isInstanceOf(AdminException.class);
  }

  @Test
  void test_already_deleted_billingKey_register_success() {

    final var productId = UUID.randomUUID();
    final var billingKeyId = UUID.randomUUID();
    final var billingKey = "billingKey";
    final var billingKeyResult = BillingKeyEntity.builder()
        .id(billingKeyId)
        .productId(productId)
        .billingKey(billingKey)
        .deleted(true)
        .build();
    final var billingKeySaveResult = BillingKeyEntity.builder()
        .id(billingKeyId)
        .productId(productId)
        .billingKey(billingKey)
        .deleted(false)
        .build();

    // when
    when(billingKeyRepository.findByProductIdAndBillingKey(productId, billingKey)).thenReturn(billingKeyResult);
    when(billingKeyRepository.countByProductIdAndDeleted(productId, false)).thenReturn(10);
    when(billingKeyRepository.save(any())).thenReturn(billingKeySaveResult);
    billingKeyService.register(productId, billingKey, "description");

    // then
    verify(billingKeyRepository, times(1)).save(any());
  }
}
