package ru.viktorgezz.laba6Karaseva.service;

import ru.viktorgezz.laba6Karaseva.CustomCandle;

import java.util.List;

public interface ExcelExportService {

    byte[] exportCandlesToExcel(List<CustomCandle> candles, List<CustomCandle> candlesMoex);
}
