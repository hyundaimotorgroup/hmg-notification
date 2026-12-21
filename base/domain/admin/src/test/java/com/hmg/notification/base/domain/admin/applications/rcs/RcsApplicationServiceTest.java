package com.hmg.notification.base.domain.admin.applications.rcs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.base.common.dto.admin.enumerate.ApplicationRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorRegion;
import com.hmg.notification.base.common.dto.admin.enumerate.VendorType;
import com.hmg.notification.base.common.dto.admin.model.payer.VendorPayerResult;
import com.hmg.notification.base.common.error.AdminException;
import com.hmg.notification.base.domain.admin.applications.rcs.model.RcsApplicationRepository;
import com.hmg.notification.base.domain.admin.applications.rcs.model.entity.RcsApplicationEntity;
import com.hmg.notification.base.domain.admin.payer.VendorPayerService;
import com.hmg.notification.base.domain.admin.payer.model.dto.VendorPayerDetailDto;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.support.DefaultTransactionDefinition;

class RcsApplicationServiceTest {

  private final RcsApplicationRepository repository;
  private final RcsApplicationService rcsApplicationService;

  public RcsApplicationServiceTest() {
    this.repository = mock(RcsApplicationRepository.class);
    this.rcsApplicationService = new RcsApplicationService(
        repository,
        new DefaultTransactionDefinition()
    );
  }

  private static final UUID PRODUCT_ID = UUID.randomUUID();
  private static final VendorPayerResult VENDOR_PAYER = new VendorPayerDetailDto(
      0L,
      "Infobip EU Payer",
      VendorType.AWS,
      List.of(NotificationType.RCS),
      "1234",
      List.of(ApplicationRegion.EU),
      List.of(VendorRegion.DE));

  private RcsApplicationEntity buildEntity(String sender, String brand) {
    return RcsApplicationEntity.builder()
        .productId(PRODUCT_ID)
        .name("test-app")
        .description("test description")
        .region(ApplicationRegion.EU)
        .applicationRegion(ApplicationRegion.EU)
        .vendorRegion(VendorRegion.DE)
        .enabled(true)
        .sender(sender)
        .brand(brand)
        .vendorPayer(VendorPayerService.toEntity(VENDOR_PAYER.payerId(), VENDOR_PAYER))
        .build();
  }

  @Test
  @DisplayName("getSenderList - 필터 조건에 맞는 결과를 반환한다")
  void getSenderList_success() {
    // given
    final var sectors = Set.of("billing");
    final var sender = "테스트발신자";
    final var brand = "HMG";
    final var entity = buildEntity(sender, brand);

    when(repository.findAll(any(Specification.class), eq(sectors)))
        .thenReturn(List.of(entity));

    // when
    final var result = rcsApplicationService.getSenderList(
        PRODUCT_ID, ApplicationRegion.KR, sectors, sender, brand
    );

    // then
    assertThat(result).hasSize(1);
    assertThat(result.get(0).sender()).isEqualTo(sender);
    assertThat(result.get(0).brand()).isEqualTo(brand);
    verify(repository).findAll(any(Specification.class), eq(sectors));
  }

  @Test
  @DisplayName("getSenderList - 필터 없이 전체 목록을 반환한다")
  void getSenderList_noFilter_returnsAll() {
    // given
    final var sectors = Set.of("ALL");
    final var entity1 = buildEntity("발신자A", "브랜드A");
    final var entity2 = buildEntity("발신자B", "브랜드B");

    when(repository.findAll(any(Specification.class), eq(sectors)))
        .thenReturn(List.of(entity1, entity2));

    // when
    final var result = rcsApplicationService.getSenderList(
        null, null, sectors, null, null
    );

    // then
    assertThat(result).hasSize(2);
  }

  @Test
  @DisplayName("getSenderList - repository가 null을 반환하면 빈 리스트를 반환한다")
  void getSenderList_whenRepositoryReturnsNull_returnsEmptyList() {
    // given
    final var sectors = Set.of("billing");

    when(repository.findAll(any(Specification.class), eq(sectors)))
        .thenReturn(null);

    // when
    final var result = rcsApplicationService.getSenderList(
        PRODUCT_ID, ApplicationRegion.KR, sectors, null, null
    );

    // then
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("getSenderList - repository가 빈 리스트를 반환하면 빈 리스트를 반환한다")
  void getSenderList_whenRepositoryReturnsEmpty_returnsEmptyList() {
    // given
    final var sectors = Set.of("billing");

    when(repository.findAll(any(Specification.class), eq(sectors)))
        .thenReturn(List.of());

    // when
    final var result = rcsApplicationService.getSenderList(
        PRODUCT_ID, ApplicationRegion.KR, sectors, "발신자", "브랜드"
    );

    // then
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("getSenderList - PersistenceException 발생 시 AdminException을 던진다")
  void getSenderList_whenPersistenceException_throwsAdminException() {
    // given
    final var sectors = Set.of("billing");

    when(repository.findAll(any(Specification.class), eq(sectors)))
        .thenThrow(new PersistenceException("DB error"));

    // when & then
    assertThatThrownBy(() -> rcsApplicationService.getSenderList(
        PRODUCT_ID, ApplicationRegion.KR, sectors, null, null
    )).isInstanceOf(AdminException.class);
  }
}
