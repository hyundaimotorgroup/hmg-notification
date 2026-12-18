package com.hmg.notification.backends.email.model.vo;

import java.io.InputStream;
import lombok.Builder;

@Builder
public record SendEmailAttachment(InputStream is, String filename) {

}
