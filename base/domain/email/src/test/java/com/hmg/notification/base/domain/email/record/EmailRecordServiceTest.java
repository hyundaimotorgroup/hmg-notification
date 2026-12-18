package com.hmg.notification.base.domain.email.record;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hmg.notification.infra.datasource.rdbms.privacy.EncryptedColumnConverter;
import com.hmg.notification.base.domain.email.record.model.dto.EmailRecordDetailDto;
import com.hmg.notification.base.domain.email.record.model.dto.SafeSearchByRecordEntryDto;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class EmailRecordServiceTest {

  private final EmailRecordEntryRepository entryRepository;
  private final EmailRecordRepository recordRepository;
  private final EmailRecordPreEncryptedRepository preEncryptedRecordRepository;
  private final EmailRecordAttachmentRepository attachmentRepository;
  private final EncryptedColumnConverter encryptedColumnConverter;
  private final EmailRecordService emailRecordService;

  public EmailRecordServiceTest() {
    this.entryRepository = mock(EmailRecordEntryRepository.class);
    this.recordRepository = mock(EmailRecordRepository.class);
    this.preEncryptedRecordRepository = mock(EmailRecordPreEncryptedRepository.class);
    this.attachmentRepository = mock(EmailRecordAttachmentRepository.class);
    this.encryptedColumnConverter = mock(EncryptedColumnConverter.class);
    this.emailRecordService = new EmailRecordService(entryRepository, recordRepository, preEncryptedRecordRepository, attachmentRepository, encryptedColumnConverter);
  }

  @Test
  void test_getRecords() {
    final var safeSearch = SafeSearchByRecordEntryDto.builder()
        .entryId(UUID.randomUUID())
        .applicationId(UUID.randomUUID())
        .bulkRecordNumber(17338212015101L)
        .build();
    final var from = ZonedDateTime.now().minusDays(1);
    final var to = ZonedDateTime.now().plusDays(1);
    final var pageRequest = PageRequest.of(0, 10, Sort.by(Sort.Order.desc("createdAt")));

    final var recordUniqueKey = new RecordUniqueKey(UUID.randomUUID(), 1733821201510L, 1L);
    final EmailRecordEntity entity = EmailRecordEntity.builder()
        .uniqueKey(recordUniqueKey)
        .build();
    final Page<EmailRecordEntity> recordEntities = new PageImpl<>(Arrays.asList(entity));

    final CriteriaBuilder cb = mock(CriteriaBuilder.class);
    final Root<EmailRecordEntity> root = mock(Root.class);
    final CriteriaQuery<?> query = mock(CriteriaQuery.class);
    final Path path = mock(Path.class);

    when(recordRepository.findAll(ArgumentMatchers.<Specification<EmailRecordEntity>>any(),
        ArgumentMatchers.any(Pageable.class))).thenReturn(recordEntities);
    when(root.get("uniqueKey")).thenReturn(path);

    Page<EmailRecordDetailDto> emailRecordDetailDtos = emailRecordService.getRecords(safeSearch, from, to, pageRequest);

    ArgumentCaptor<Specification<EmailRecordEntity>> captor = ArgumentCaptor.forClass(Specification.class);

    verify(recordRepository, times(1)).findAll(captor.capture(),
        ArgumentMatchers.any(Pageable.class));

    captor.getValue().toPredicate(root, query, cb);

    verify(path, times(1)).get("collectorId");
    verify(path, times(1)).get("recordSequence");
    assertEquals(1, emailRecordDetailDtos.getSize());
    assertEquals(17338212015101L, emailRecordDetailDtos.get().findFirst().get().bulkRecordNumber().longValue());
  }

}