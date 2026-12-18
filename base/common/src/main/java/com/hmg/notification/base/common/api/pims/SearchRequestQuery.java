package com.hmg.notification.base.common.api.pims;

public interface SearchRequestQuery {
  String from();

  String to();

  String recipient();

  String sender();

  String recordId();

  String templateName();

  Integer page();

  Integer size();

}
