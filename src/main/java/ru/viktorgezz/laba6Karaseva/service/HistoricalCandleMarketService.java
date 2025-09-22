package ru.viktorgezz.laba6Karaseva.service;

import ru.viktorgezz.laba6Karaseva.CustomCandle;

import java.util.List;

public interface HistoricalCandleMarketService {

    List<CustomCandle> fetchCandlesForLastYearByTickerCompany(String ticker);

    List<CustomCandle> fetchCandlesForLastYearByIndex(String index);
}
