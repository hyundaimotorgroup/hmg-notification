package com.hmg.notification.base.common.utils;

import com.hmg.notification.base.common.dto.admin.enumerate.NotificationType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFDataFormat;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class TemplateUtils {

  private static final String SHEET_NAME = "Sheet1";
  private static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
  private static final String CONTENT_DISPOSITION = "attachment; filename=sample.xlsx";
  private static final String COOKIE_HEADER = "fileDownload=true; path=/";

  private static final List<String> SMS_HEADER_RECIPIENT = List.of("recipientNumber");
  private static final List<String> KAKAOTALK_HEADER_RECIPIENT = List.of("recipientNumber");
  private static final List<String> EMAIL_HEADER_RECIPIENT = List.of("toEmail", "toName");
  private static final List<String> PUSH_HEADER_RECIPIENT = List.of("deviceId");

  private TemplateUtils() {
  }

  public static void downloadSampleExcel(final NotificationType notificationType, final List<String> parameterKeys, final HttpServletResponse response) throws IOException {
    try (XSSFWorkbook wb = new XSSFWorkbook();
        OutputStream os = response.getOutputStream()) {
      XSSFSheet sheet = wb.createSheet(SHEET_NAME);

      XSSFCellStyle textCellStyle = createTextCellStyle(wb);
      XSSFCellStyle headerCellStyle = createHeaderCellStyle(wb);

      createHeaderRow(sheet, headerCellStyle, notificationType, parameterKeys);

      sheet.setDefaultColumnStyle(0, textCellStyle);

      setResponseHeaders(response);

      wb.write(os);
      os.flush();
    }
  }

  private static void createHeaderRow(XSSFSheet sheet, XSSFCellStyle headerCellStyle, NotificationType notificationType, List<String> parameterKeys) {
    XSSFRow headerRow = sheet.createRow(0);

    int colIndex = 0;
    List<String> headerKeys = new ArrayList<>();

    switch (notificationType) {
      case SMS -> headerKeys.addAll(SMS_HEADER_RECIPIENT);
      case EMAIL -> headerKeys.addAll(EMAIL_HEADER_RECIPIENT);
      case KAKAOTALK -> headerKeys.addAll(KAKAOTALK_HEADER_RECIPIENT);
      case PUSH -> headerKeys.addAll(PUSH_HEADER_RECIPIENT);
    }

    headerKeys.addAll(parameterKeys);

    for (String key : headerKeys) {
      XSSFCell cell = headerRow.createCell(colIndex++);
      cell.setCellValue(key);
      cell.setCellStyle(headerCellStyle);
    }
  }

  private static XSSFCellStyle createHeaderCellStyle(XSSFWorkbook workbook) {
    XSSFCellStyle style = workbook.createCellStyle();
    XSSFFont font = workbook.createFont();
    font.setBold(true);
    style.setFont(font);
    return style;
  }

  private static XSSFCellStyle createTextCellStyle(XSSFWorkbook workbook) {
    XSSFCellStyle cellStyle = workbook.createCellStyle();
    XSSFDataFormat dataFormat = workbook.createDataFormat();
    cellStyle.setDataFormat(dataFormat.getFormat("@")); // Text format
    return cellStyle;
  }

  private static void setResponseHeaders(HttpServletResponse response) {
    response.setContentType(CONTENT_TYPE);
    response.setHeader("Content-Disposition", CONTENT_DISPOSITION);
    response.setHeader("Set-Cookie", COOKIE_HEADER);
  }
}
