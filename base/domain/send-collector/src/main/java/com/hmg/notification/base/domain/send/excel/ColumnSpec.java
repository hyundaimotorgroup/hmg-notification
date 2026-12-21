package com.hmg.notification.base.domain.send.excel;

import org.apache.poi.ss.usermodel.CellType;

public record ColumnSpec(Integer columnNumber, String columnName, CellType cellType, boolean required) {

  public ColumnSpec(Integer columnNumber, String columnName, CellType cellType) {
    this(columnNumber, columnName, cellType, true);
  }
}