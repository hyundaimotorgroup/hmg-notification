package com.hmg.notification.integration.api.admin.config.privacy;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

public class MaskingSerializer extends StdSerializer<String> {

  private MaskingType maskingType;

  public MaskingSerializer() {
    super(String.class);
  }

  protected MaskingSerializer(MaskingType maskingType) {
    super(String.class);
    this.maskingType = maskingType;
  }

  @Override
  public ValueSerializer<?> createContextual(SerializationContext serializationContext,
      BeanProperty beanProperty) {
    if (beanProperty != null) {
      var maskingType = beanProperty.getAnnotation(Masking.class);
      if (maskingType != null) {
        return new MaskingSerializer(maskingType.type());
      }
    }
    return this;
  }

  @Override
  public void serialize(String value, JsonGenerator jsonGenerator,
      SerializationContext serializationContext) throws JacksonException {
    jsonGenerator.writeString(Masker.masking(maskingType, value));
  }
}
