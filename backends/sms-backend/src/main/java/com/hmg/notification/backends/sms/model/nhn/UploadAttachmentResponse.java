package com.hmg.notification.backends.sms.model.nhn;

public record UploadAttachmentResponse(UploadData data) {
  public record UploadData(
      Integer fileId,
      String fileName,
      String filePath) {}

}
