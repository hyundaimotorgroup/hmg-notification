package com.hmg.notification.integration.api.send.service;

import com.hmg.notification.base.common.error.BulkSendException;
import com.hmg.notification.base.common.error.ErrorType;
import com.hmg.notification.base.domain.send.excel.ColumnSpec;
import com.hmg.notification.base.domain.send.excel.ExcelReceiver;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.exceptions.OpenXML4JException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.binary.XSSFBSheetHandler.SheetContentsHandler;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFReader.SheetIterator;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFComment;
import org.springframework.stereotype.Service;
import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
public class SaxFileReader implements ExcelFileReader {

  @Override
  public ExcelReceiverBatch parseExcel(Path path, ExcelReceiverType receiverType) {
    AtomicInteger totalCount = new AtomicInteger(0);
    AtomicReference<List<String>> parameterKeys = new AtomicReference<>();
    var receiverFlux = Flux.<ExcelReceiver>create(sink -> {
      try (InputStream inputStream = Files.newInputStream(path);
          OPCPackage opcPackage = OPCPackage.open(inputStream)) {

        XSSFReader xssfReader = new XSSFReader(opcPackage);
        StylesTable styles = xssfReader.getStylesTable();
        ReadOnlySharedStringsTable sst = new ReadOnlySharedStringsTable(opcPackage);

        SAXParserFactory saxParserFactory = SAXParserFactory.newInstance();
        saxParserFactory.setNamespaceAware(true);
        saxParserFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        saxParserFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        saxParserFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        saxParserFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        SAXParser saxParser = saxParserFactory.newSAXParser();
        XMLReader xmlReader = saxParser.getXMLReader();

        var sheets = xssfReader.getSheetsData();
        if (sheets.hasNext()) {
          SheetIterator sheetIterator = (SheetIterator) sheets;

          try (InputStream sheetStream = sheetIterator.next()) {
            InputSource inputSource = new InputSource(sheetStream);
            ExcelSheetHandler sheetHandler = new ExcelSheetHandler(sink, receiverType, totalCount);
            sheetHandler.setSheetType(sheetIterator.getSheetName());

            ContentHandler handle = new XSSFSheetXMLHandler(styles, sst, sheetHandler, false);

            xmlReader.setContentHandler(handle);
            xmlReader.parse(inputSource);
            parameterKeys.set(sheetHandler.getParameterKeys());
          }
        }
        sink.complete();
      } catch (IOException | ParserConfigurationException | OpenXML4JException | SAXException e) {
        log.error("Failed to read Excel file via SAX", e);
        sink.error(BulkSendException.of("Excel read error", ErrorType.BULK_RECIPIENT_EXCEL_READ_ERROR));
      }
    }).subscribeOn(Schedulers.boundedElastic());
    return new ExcelReceiverBatch(receiverFlux, receiverType, parameterKeys, totalCount.get());
  }

  @Getter
  @Setter
  private static class ExcelSheetHandler implements SheetContentsHandler {

    private final FluxSink<ExcelReceiver> sink;
    private final ExcelReceiverType receiverType;
    private final List<ColumnSpec> mandatoryColumns;
    private List<ColumnSpec> parameterColumns;
    private List<String> parameterKeys;
    private final AtomicInteger totalCount;

    private int lastColumnNumber = -1;
    private int currentRowNumber = 0;
    private List<String> currentRow = new ArrayList<>();
    private String sheetType = "";

    public ExcelSheetHandler(FluxSink<ExcelReceiver> sink, ExcelReceiverType receiverType, AtomicInteger totalCount) {
      this.sink = sink;
      this.receiverType = receiverType;
      this.mandatoryColumns = receiverType.getMandatoryColumns();
      this.totalCount = totalCount;
    }

    @Override
    public void startRow(int rowNum) {
      this.lastColumnNumber = -1;
      this.currentRowNumber = rowNum;
    }

    @Override
    public void cell(String cellReference, String value, XSSFComment comment) {
      // ex1) cellReference: A1, value: receiverNumber
      // ex2) cellReference: B2, value: 01011111111
      int currentColumnNumber = (new CellReference(cellReference)).getCol();
      int emptyColumnCount = currentColumnNumber - lastColumnNumber - 1;

      for (int i = 0; i < emptyColumnCount; i++) {
        /*
        | receiverNumber | key1 | key2 | key3 |
        | -------------- | ---- | ---- | ---- |
        | 01011111111    |      |      | val3 |

        Set key1, key2 values as null 
        */
        currentRow.add(null);
      }

      lastColumnNumber = currentColumnNumber;
      currentRow.add(value);
    }

    @Override
    public void headerFooter(String text, boolean isHeader, String tagName) {
      // unused
    }

    @Override
    public void endRow(int rowNum) {
      if (rowNum == 0) {
        // Header row
        parameterColumns = new ArrayList<>();
        int startColumnNumber = mandatoryColumns.size();
        for (int columnNumber = startColumnNumber; columnNumber < currentRow.size(); columnNumber++) {
          parameterColumns.add(new ColumnSpec(columnNumber, currentRow.get(columnNumber), CellType.STRING));
        }
        parameterKeys = parameterColumns.stream().map(ColumnSpec::columnName).toList();
      } else {
        // Data row
        Map<String, String> mandatoryFields = new HashMap<>();
        Map<String, String> parameterFields = new HashMap<>();

        for (ColumnSpec mandatoryColumn : mandatoryColumns) {
          String value = currentRow.size() > mandatoryColumn.columnNumber() ? currentRow.get(mandatoryColumn.columnNumber()) : null;
          if (value == null && mandatoryColumn.required()) {
            // FIXME throw exception to quit immediately
            sink.error(BulkSendException.of("Mandatory column is empty", ErrorType.BULK_SEND_TYPE_ERROR));
          }
          mandatoryFields.put(mandatoryColumn.columnName(), value);
        }

        if (parameterColumns != null) {
          for (ColumnSpec parameterColumn : parameterColumns) {
            String value = currentRow.size() > parameterColumn.columnNumber() ? currentRow.get(parameterColumn.columnNumber()) : null;
            if (value != null) {
              parameterFields.put(parameterColumn.columnName(), value);
            }
          }
        }
        ExcelReceiver receiver = receiverType.getFactory().apply(mandatoryFields, parameterFields);
        sink.next(receiver);
        totalCount.incrementAndGet();
      }
      currentRow.clear();
    }

    @Override
    public void hyperlinkCell(String cellReference, String formattedValue, String url, String toolTip, XSSFComment comment) {
      // unused
    }
  }
}
