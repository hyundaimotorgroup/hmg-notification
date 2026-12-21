package com.hmg.notification.backends.email;

import com.hmg.notification.base.common.error.AwsException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.modules.csp.aws.clients.AwsS3ClientFactory;
import java.io.IOException;
import java.io.InputStream;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Slf4j
@Component("emailAwsS3Client")
public class AwsS3Client {

  private final S3Client s3Client;
  private final Bucket bucket;

  public AwsS3Client(
      @NonNull final AwsS3ClientFactory s3ClientFactory,
      @NonNull final Bucket awsS3Bucket) {
    this.s3Client = s3ClientFactory.getDefaultClient();
    this.bucket = awsS3Bucket;
  }

  public String saveObject(final UUID productId, final MultipartFile file) {
    final var key = generateKey(productId, file.getName());

    try {
      final var request =
          PutObjectRequest.builder()
              .bucket(bucket.name())
              .key(key)
              .acl(ObjectCannedACL.PRIVATE)
              .contentLength(file.getSize())
              .build();
      final var body = RequestBody.fromInputStream(file.getInputStream(), file.getSize());
      final var result = s3Client.putObject(request, body);
      if (!result.sdkHttpResponse().isSuccessful()) {
        log.error("Put object to S3 failed due to sdk error; productId: {}, s3://{}/{}", productId, bucket.name(), key);
        throw AwsException.of("Failed to put object to S3; " + productId + ", " + file.getName(),
            ErrorType.AWS_S3_CLIENT_ERROR);
      }
      return key;
    } catch (S3Exception e) {
      log.error(
          "Put object to S3 failed; productId:{} s3://{}/{}",
          productId,
          bucket.name(),
          key,
          e);
      throw AwsException.of(
          "Failed to put object to S3; " + productId + ", " + file.getName(),
          ErrorType.AWS_S3_CLIENT_ERROR,
          e);
    } catch (IOException e) {
      log.error(
          "Multipart file stream failed; productId:{} fileName: {}",
          productId,
          file.getName());
      throw AwsException.of(
          "Failed to put object to S3; " + productId + ", " + file.getName(),
          ErrorType.AWS_S3_CLIENT_ERROR,
          e);
    }
  }

  private static String generateKey(final UUID productId, final String name) {
    return "email-attachments/"
            + productId
            + "/"
            + name
            + "/"
            + ZonedDateTime.now()
            .withZoneSameInstant(ZoneId.of("UTC"))
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
  }

  public InputStream getAttachmentByteInputStream(final String key) {
    try {
      var request = GetObjectRequest.builder().bucket(bucket.name()).key(key).build();
      var response = s3Client.getObject(request, ResponseTransformer.toBytes());
      return response.asInputStream();
    } catch (S3Exception e) {
      log.error("Get object from S3 failed; s3://{}/{}", bucket.name(), key, e);
      throw AwsException.of("Failed to get object from S3", ErrorType.AWS_S3_CLIENT_ERROR, e);
    }
  }
}
