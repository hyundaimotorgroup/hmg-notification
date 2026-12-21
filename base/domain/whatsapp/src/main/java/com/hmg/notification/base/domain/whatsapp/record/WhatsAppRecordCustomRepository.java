package com.hmg.notification.base.domain.whatsapp.record;

import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface WhatsAppRecordCustomRepository {

  Slice<WhatsAppRecordEntity> findAll(
      Specification<WhatsAppRecordEntity> specification,
      Set<String> sectors,
      Pageable pageable);
}
