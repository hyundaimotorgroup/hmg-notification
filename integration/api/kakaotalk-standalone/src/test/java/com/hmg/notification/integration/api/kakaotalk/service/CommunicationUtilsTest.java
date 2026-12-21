package com.hmg.notification.integration.api.kakaotalk.service;

import com.hmg.notification.base.common.dto.admin.model.applications.kakaotalk.KakaotalkApplicationResult;
import com.hmg.notification.base.domain.admin.applications.kakaotalk.model.dto.KakaotalkApplicationDetailDto;
import java.time.ZonedDateTime;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class CommunicationUtilsTest {

  @Test
  void test_toSenderResponse() {
    final KakaotalkApplicationResult result = KakaotalkApplicationDetailDto.builder()
        .applicationId(UUID.randomUUID())
        .channelId("@channelId")
        .channelSenderKey("channelSenderKey")
        .channelCategoryCode("999999")
        .createdAt(ZonedDateTime.now())
        .createdBy("SYSTEM")
        .updatedAt(ZonedDateTime.now())
        .updatedBy("SYSTEM")
        .build();

    final var response = CommunicationUtils.toResponse(result);

    Assertions.assertThat(response)
        .usingRecursiveComparison()
        .ignoringFields("applicationId")
        .isEqualTo(result);

    Assertions.assertThat(response.applicationId())
        .isEqualTo(result.applicationId().toString());
  }

}