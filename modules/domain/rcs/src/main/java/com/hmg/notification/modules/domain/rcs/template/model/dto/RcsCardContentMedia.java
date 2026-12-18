package com.hmg.notification.modules.domain.rcs.template.model.dto;

import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PROTECTED)
public record RcsCardContentMedia(
    RcsFile file,
    RcsThumbnail thumbnail,
    String height
) {

}
