package ru.viktorgezz.laba6Karaseva.service;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import ru.viktorgezz.laba6Karaseva.CustomCandle;

import java.io.ByteArrayOutputStream;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ExcelExportServiceImpl implements ExcelExportService {

    @SneakyThrows
    public byte[] exportCandlesToExcel(
            List<CustomCandle> candlesCompany,
            List<CustomCandle> candlesMoex
    ) {
        candlesCompany = rowList(candlesCompany, candlesMoex);
        candlesMoex = rowList(candlesMoex, candlesCompany);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Candles");

            // Стиль для даты
            CreationHelper creationHelper = workbook.getCreationHelper();
            CellStyle dateCellStyle = workbook.createCellStyle();
            dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));

            // Заголовки
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(1).setCellValue("Time");
            headerRow.createCell(2).setCellValue("Close");
            headerRow.createCell(3).setCellValue("Time");
            headerRow.createCell(4).setCellValue("Close");

            log.info("candlesCompany size: {}", candlesCompany.size());

            int maxRows = Math.max(candlesCompany.size(), candlesMoex.size());

            // Предварительно создаем все необходимые строки
            for (int i = 1; i <= maxRows; i++) {
                sheet.createRow(i);
            }

            int rowIdx = 1;
            for (CustomCandle candle : candlesCompany) {
                Row row = sheet.getRow(rowIdx); // Получаем уже созданную строку

                // Дата с форматированием
                Cell timeCell = row.createCell(1);
                timeCell.setCellValue(candle.time());
                timeCell.setCellStyle(dateCellStyle);

                // Close
                row.createCell(2).setCellValue(candle.close().toString());

                rowIdx++;
            }

            log.info("candlesMoex size: {}", candlesMoex.size());

            int rowIdx2 = 1;
            for (CustomCandle candle : candlesMoex) {
                Row row = sheet.getRow(rowIdx2); // Получаем уже созданную строку

                // Дата с форматированием
                Cell timeCell = row.createCell(3);
                timeCell.setCellValue(candle.time());
                timeCell.setCellStyle(dateCellStyle);

                // Close
                row.createCell(4).setCellValue(candle.close().toString());

                rowIdx2++;
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private List<CustomCandle> rowList(
            List<CustomCandle> candlesReturn,
            List<CustomCandle> candles2
    ) {
        Set<Timestamp> indexTimestamps = candles2.stream()
                .map(CustomCandle::time)
                .collect(Collectors.toSet());

        return candlesReturn.stream()
                .filter(candle -> indexTimestamps.contains(candle.time()))
                .toList();
    }
}
