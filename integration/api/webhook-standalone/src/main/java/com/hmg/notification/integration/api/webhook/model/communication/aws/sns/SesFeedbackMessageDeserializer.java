package com.hmg.notification.integration.api.webhook.model.communication.aws.sns;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;
import com.hmg.notification.integration.api.webhook.model.communication.aws.ses.AwsSesFeedbackRequest;

public class SesFeedbackMessageDeserializer extends ValueDeserializer<AwsSesFeedbackRequest> {

  private static final TypeReference<AwsSesFeedbackRequest> TYPE = new TypeReference<>() {};
  @Override
  public AwsSesFeedbackRequest deserialize(JsonParser jsonParser, DeserializationContext deserializationContext)
      throws JacksonException {
    ObjectReadContext ctx = jsonParser.objectReadContext();
    JsonNode node = ctx.readTree(jsonParser);
    return ctx.readValue(ctx.createParser(node.asText()), AwsSesFeedbackRequest.class);
  }
}
