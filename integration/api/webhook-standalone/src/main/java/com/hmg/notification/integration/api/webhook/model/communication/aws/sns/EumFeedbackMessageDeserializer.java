package com.hmg.notification.integration.api.webhook.model.communication.aws.sns;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import com.hmg.notification.integration.api.webhook.model.communication.aws.eum.AwsEumFeedbackRequest;

public class EumFeedbackMessageDeserializer extends ValueDeserializer<AwsEumFeedbackRequest> {

  private static final TypeReference<AwsEumFeedbackRequest> TYPE = new TypeReference<>() {
  };

  @Override
  public AwsEumFeedbackRequest deserialize(JsonParser jsonParser, DeserializationContext deserializationContext)
      throws JacksonException {
    ObjectReadContext ctx = jsonParser.objectReadContext();
    JsonNode node = ctx.readTree(jsonParser);
    return ctx.readValue(ctx.createParser(node.asText()), AwsEumFeedbackRequest.class);
  }
}
