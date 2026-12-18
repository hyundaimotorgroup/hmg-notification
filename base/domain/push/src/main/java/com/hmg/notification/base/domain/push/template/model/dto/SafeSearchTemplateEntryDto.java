package com.hmg.notification.base.domain.push.template.model.dto;

import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchTemplateEntryDto(UUID applicationId, PageRequest pageRequest) {

}
