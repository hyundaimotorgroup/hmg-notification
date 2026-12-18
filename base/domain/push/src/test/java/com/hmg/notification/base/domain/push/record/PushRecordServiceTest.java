package com.hmg.notification.base.domain.push.record;

import com.hmg.notification.base.common.dto.push.enumerate.PlatformType;
import com.hmg.notification.base.domain.push.record.model.dto.InsertRecordDto;
import com.hmg.notification.base.domain.push.record.model.dto.SafeSearchRecordByIdDto;
import java.util.Set;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
//@ComponentScan(basePackages = "com.hmg.notification.modules.datasources.opensearch")
public class PushRecordServiceTest {

  private final PushRecordService service;

  public PushRecordServiceTest(@Autowired final PushRecordService pushRecordService) {
    this.service = pushRecordService;
  }

  //  @Test
  public void searchTest_Success() {
    final var applicationId = UUID.fromString("982c0335-7ae8-4677-8d9e-04cd5e862fd5");
    final var deviceId = UUID.fromString("94bfba93-7276-4957-8476-d9d2538b824b");
    final var results = service.getRecordsByDeviceAndTags(applicationId, deviceId, "tag1", 0, 30);

    log.info("{}", results.size());
    log.info("{}", results);
  }

  //  @Test
  public void test() {
    final var applicationId = UUID.fromString("982c0335-7ae8-4677-8d9e-04cd5e862fd5");
    final var entryId = UUID.randomUUID();
    final var deviceId = UUID.randomUUID();
    final var apnsPayload = "{\"android\": {\"foo\": \"bar\"}, \"hello\": \"world\", \"hmg\": {\"notification\": \"best\"}}";
    final var gcmPayload = "{\"ios\": {\"foo\": \"bar\"}, \"hello\": \"world\", \"hmg\": {\"notification\": \"best\"}}";
    final var awsPayload = "{\"apns\": " + apnsPayload + ", \"gcm\": " + gcmPayload + "}";
    final var insertRecord = InsertRecordDto.builder()
        .applicationId(applicationId)
        .entryId(entryId)
        .payloadId(1)
        .token("test-token")
        .alias("test-alias")
        .platform(PlatformType.ANDROID)
        .awsPayload(awsPayload)
        .deviceId(deviceId)
        .locale("kr")
        .token("test-token")
        .tags(Set.of("tag1", "tag3"))
        .build();
    for (int i = 0; i < 100; i++) {
      var record = service.insertRecord(insertRecord);
      final var safeSearch = SafeSearchRecordByIdDto.builder().applicationId(applicationId)
          .recordId(record.recordId()).build();
      record = service.updateRecordStatusAsRequestSubmitted(safeSearch, "test-aws-msg", awsPayload);
      final var result = this.service.insertHistory(record);

      log.info("Result : {}", result);
    }
  }

}
