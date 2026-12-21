package com.hmg.notification.base.domain.push.device.model.dto;

import java.util.UUID;
import lombok.Builder;
import org.springframework.data.domain.PageRequest;

@Builder
public record SafeSearchByAliasDto(String alias, UUID applicationId, PageRequest pageRequest) {

}
