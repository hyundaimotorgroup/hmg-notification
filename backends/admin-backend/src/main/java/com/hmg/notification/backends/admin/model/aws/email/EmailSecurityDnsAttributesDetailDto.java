package com.hmg.notification.backends.admin.model.aws.email;

import com.hmg.notification.base.common.dto.admin.model.applications.email.EmailSecurityDnsAttributes;
import lombok.Builder;

@Builder
public record EmailSecurityDnsAttributesDetailDto(
    boolean dkimReady,
    String dkimPublicKey,
    String dkimSelector,
    boolean spfReady,
    String spfDomain,
    String spfMxValue,
    String spfTxtValue,
    String dmarcDomain,
    String dmarcValue) implements EmailSecurityDnsAttributes {
}
