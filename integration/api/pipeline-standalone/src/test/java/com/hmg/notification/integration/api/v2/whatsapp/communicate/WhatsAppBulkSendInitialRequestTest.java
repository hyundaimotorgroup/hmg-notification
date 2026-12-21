package com.hmg.notification.integration.api.v2.whatsapp.communicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hmg.notification.base.common.error.BulkSendException;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WhatsAppBulkSendInitialRequestTest {

  private WhatsAppBulkSendInitialRequest request(String scheduledAt, String requestClosedAt, String submitClosedAt) {
    return new WhatsAppBulkSendInitialRequest(
        "550e8400-e29b-41d4-a716-446655440000", "en", "trackingKey",
        requestClosedAt, submitClosedAt, scheduledAt,
        List.of(), false);
  }

  @Test
  @DisplayName("requestClosedAt/submitClosedAt 기본 값 1day")
  void toSchedule_without_scheduledAt() {
    final var before = ZonedDateTime.now().plusDays(1);
    final var schedule = request(null, null, null).toSchedule();
    final var after = ZonedDateTime.now().plusDays(1);

    assertThat(schedule.scheduledAt()).isNull();
    assertThat(schedule.requestClosedAt()).isBetween(before, after);
    assertThat(schedule.submitClosedAt()).isBetween(before, after);
  }

  @Test
  @DisplayName("scheduledAt이 과거이면 BulkSendException 발생")
  void toSchedule_past_scheduledAt_throws_exception() {
    assertThatThrownBy(() -> request(ZonedDateTime.now().minusHours(1).toString(), null, null).toSchedule())
        .isInstanceOf(BulkSendException.class);
  }

  @Test
  @DisplayName("requestClosedAt/submitClosedAt 기본값은 scheduledAt + 1day")
  void toSchedule_future_scheduledAt() {
    final var futureScheduledAt = ZonedDateTime.now().plusHours(3).withSecond(30).withNano(500);
    final var schedule = request(futureScheduledAt.toString(), null, null).toSchedule();

    final var expected = futureScheduledAt.withSecond(0).withNano(0);
    assertThat(schedule.scheduledAt()).isEqualTo(expected);
    assertThat(schedule.requestClosedAt()).isEqualTo(expected);
    assertThat(schedule.submitClosedAt()).isEqualTo(expected.plusDays(1));
  }

  @Test
  @DisplayName("requestClosedAt이 submitClosedAt보다 이후이면 BulkSendException 발생 (scheduledAt 있는 경우)")
  void toSchedule_requestClosedAt_after_submitClosedAt_with_scheduledAt_throws_exception() {
    final var scheduledAt = ZonedDateTime.now().plusHours(1);
    final var submitClosedAt = scheduledAt.plusHours(1);
    final var requestClosedAt = submitClosedAt.plusHours(1); // requestClosedAt > submitClosedAt

    assertThatThrownBy(() -> request(scheduledAt.toString(), requestClosedAt.toString(), submitClosedAt.toString()).toSchedule())
        .isInstanceOf(BulkSendException.class);
  }

  @Test
  @DisplayName("submitClosedAt이 scheduledAt과 같거나 이전이면 BulkSendException 발생")
  void toSchedule_submitClosedAt_not_after_scheduledAt_throws_exception() {
    final var scheduledAt = ZonedDateTime.now().plusHours(2).withSecond(0).withNano(0);
    final var requestClosedAt = scheduledAt.minusHours(1);
    final var submitClosedAt = scheduledAt; // submitClosedAt == scheduledAtDateTime (이후여야 함)

    assertThatThrownBy(() -> request(scheduledAt.toString(), requestClosedAt.toString(), submitClosedAt.toString()).toSchedule())
        .isInstanceOf(BulkSendException.class);
  }

  @Test
  @DisplayName("requestClosedAt이 submitClosedAt보다 이후이면 BulkSendException 발생 (scheduledAt 없는 경우)")
  void toSchedule_requestClosedAt_after_submitClosedAt_without_scheduledAt_throws_exception() {
    final var submitClosedAt = ZonedDateTime.now().plusDays(1);
    final var requestClosedAt = submitClosedAt.plusHours(1); // requestClosedAt > submitClosedAt

    assertThatThrownBy(() -> request(null, requestClosedAt.toString(), submitClosedAt.toString()).toSchedule())
        .isInstanceOf(BulkSendException.class);
  }

  @Test
  @DisplayName("requestClosedAt == submitClosedAt이면 정상 처리")
  void toSchedule_requestClosedAt_equals_submitClosedAt_succeeds() {
    final var scheduledAt = ZonedDateTime.now().plusHours(1);
    final var closedAt = scheduledAt.plusHours(1); // requestClosedAt == submitClosedAt, 둘 다 scheduledAt 이후

    final var schedule = request(scheduledAt.toString(), closedAt.toString(), closedAt.toString()).toSchedule();

    assertThat(schedule.requestClosedAt()).isEqualTo(schedule.submitClosedAt());
  }
}