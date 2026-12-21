package com.hmg.notification.integration.api.send.service;

import com.hmg.notification.base.domain.send.excel.ExcelReceiverBatch;
import com.hmg.notification.base.domain.send.excel.ExcelReceiverType;
import java.nio.file.Path;

public interface ExcelFileReader {

  ExcelReceiverBatch parseExcel(Path path, ExcelReceiverType receiverType);
}
