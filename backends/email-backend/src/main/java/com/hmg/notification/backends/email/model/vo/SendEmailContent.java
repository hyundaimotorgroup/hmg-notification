package com.hmg.notification.backends.email.model.vo;

import java.io.InputStream;
import lombok.Builder;

@Builder
public record SendEmailContent(InputStream is, String filename, String cid) {

}
