package com.hmg.notification.integration.api.admin.model.communication.applications.email;

import lombok.Builder;

@Builder
public record EmailSecurityAttributesResponse(
    boolean dkimReady,
    String dkimPublicKey,
    String dkimSelector,
    boolean spfReady,
    String spfDomain,
    String spfMxValue,
    String spfTxtValue,
    String dmarcDomain,
    String dmarcValue
) {

}
