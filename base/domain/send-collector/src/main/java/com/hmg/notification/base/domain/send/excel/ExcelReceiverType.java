package com.hmg.notification.base.domain.send.excel;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.poi.ss.usermodel.CellType;

@Getter
@AllArgsConstructor
public enum ExcelReceiverType {
  SMS(
      SmsReceiver.class,
      SmsReceiver::new,
      "sms",
      List.of(new ColumnSpec(0, "recipientNumber", CellType.STRING))
  ),
  EMAIL(
      EmailReceiver.class,
      EmailReceiver::new,
      "email",
      List.of(
          new ColumnSpec(0, "toEmail", CellType.STRING),
          new ColumnSpec(1, "toName", CellType.STRING, false)
      )
  ),
  PUSH(
      PushReceiver.class,
      PushReceiver::new,
      "push",
      List.of(
          new ColumnSpec(0, "deviceId", CellType.STRING)
//          new ColumnSpec(1, "type", CellType.STRING)
      )
  );

  private final Class<? extends ExcelReceiver> targetClass;
  private final BiFunction<Map<String, String>, Map<String, String>, ? extends ExcelReceiver> factory;
  private final String keyName;
  private final List<ColumnSpec> mandatoryColumns;

  private static final Map<String, ExcelReceiverType> TYPE_MAP;

  static {
    TYPE_MAP = Arrays.stream(ExcelReceiverType.values())
        .collect(Collectors.toUnmodifiableMap(ExcelReceiverType::getKeyName, receiverType -> receiverType));
  }

  public static ExcelReceiverType getReceiverType(final String keyName) {
    return TYPE_MAP.get(keyName);
  }
}
