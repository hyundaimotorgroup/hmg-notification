package com.hmg.notification.infra.datasource.rdbms.audit;

import java.util.Optional;
import org.springframework.data.domain.AuditorAware;

public class SystemAuditorProvider implements AuditorAware<String> {

  @Override
  public Optional<String> getCurrentAuditor() {
    return Optional.of("system");
  }
}