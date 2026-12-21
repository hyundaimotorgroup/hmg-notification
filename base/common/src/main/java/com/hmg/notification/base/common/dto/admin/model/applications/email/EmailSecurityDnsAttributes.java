package com.hmg.notification.base.common.dto.admin.model.applications.email;

public interface EmailSecurityDnsAttributes {

  boolean dkimReady();

  String dkimPublicKey();

  String dkimSelector();

  boolean spfReady();

  String spfDomain();

  String spfMxValue();

  String spfTxtValue();

  String dmarcDomain();

  String dmarcValue();

}
