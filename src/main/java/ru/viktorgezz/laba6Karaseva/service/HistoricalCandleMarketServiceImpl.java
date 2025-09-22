package ru.viktorgezz.laba6Karaseva.service;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.tinkoff.piapi.contract.v1.*;
import ru.tinkoff.piapi.core.InstrumentsService;
import ru.tinkoff.piapi.core.MarketDataService;
import ru.viktorgezz.laba6Karaseva.ConnectTApiInvest;
import ru.viktorgezz.laba6Karaseva.CustomCandle;
import ru.viktorgezz.laba6Karaseva.exception.BusinessException;
import ru.viktorgezz.laba6Karaseva.exception.ErrorCode;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static ru.tinkoff.piapi.core.utils.MapperUtils.mapUnitsAndNanos;

@Service
@Slf4j
public class HistoricalCandleMarketServiceImpl implements HistoricalCandleMarketService {

    private final int TIME_BACK = 365;

    private final MarketDataService marketDataService;
    private final InstrumentsService instrumentsService;

    @Autowired
    public HistoricalCandleMarketServiceImpl(
            ConnectTApiInvest apiInvest
    ) {
        this.marketDataService = apiInvest.getInvestApi().getMarketDataService();
        this.instrumentsService = apiInvest.getInvestApi().getInstrumentsService();
    }

    @SneakyThrows
    @Override
    public List<CustomCandle> fetchCandlesForLastYearByTickerCompany(
            final String ticker
    ) {
        return fetchIntervalCandlesForTimeByFigi(
                getUidByTickerCompany(ticker).orElseThrow(() ->
                        new BusinessException(ErrorCode.TICKER_NOT_FOUND, ticker)),
                TIME_BACK,
                CandleInterval.CANDLE_INTERVAL_DAY
        );
    }

    // 4821c9aa-36e8-4743-b37c-861e58581b25 - IMOEX
    public List<CustomCandle> fetchCandlesForLastYearByIndex(String index) {
        return fetchIntervalCandlesForTimeByFigi(
                getUidByIndex(index).orElseThrow(() ->
                        new BusinessException(ErrorCode.TICKER_NOT_FOUND, index)),
                TIME_BACK,
                CandleInterval.CANDLE_INTERVAL_DAY
        );
    }


    private List<CustomCandle> fetchIntervalCandlesForTimeByFigi(
            final String uid,
            final int minutesBack,
            final CandleInterval interval
    ) {
        try {
            return marketDataService.getCandlesSync(
                            uid,
                            Instant.now().minus(minutesBack, ChronoUnit.DAYS),
                            Instant.now(),
                            interval
                    )
                    .stream().map(candle -> new CustomCandle(
                            convertQuotationToBigDecimal(candle.getOpen()),
                            convertQuotationToBigDecimal(candle.getClose()),
                            convertQuotationToBigDecimal(candle.getHigh()),
                            convertQuotationToBigDecimal(candle.getLow()),
                            candle.getVolume(),
                            convertProtobufToSqlTimestamp(candle.getTime())
                    ))
                    .collect(Collectors.toList());
        } catch (RuntimeException e) {
            log.error("Figi: {} not found. Error: {}", uid, e.getMessage());
            return List.of();
        }
    }

    private static BigDecimal convertQuotationToBigDecimal(Quotation price) {
        if (price == null) {
            log.error("Price equal null");
            return BigDecimal.ZERO;
        }
        return mapUnitsAndNanos(price.getUnits(), price.getNano());
    }

    private static Timestamp convertProtobufToSqlTimestamp(com.google.protobuf.Timestamp time) {
        return java.sql.Timestamp.from(Instant.ofEpochSecond(time.getSeconds(), time.getNanos()));
    }

    private Optional<String> getUidByTickerCompany(final String ticker) {
        return instrumentsService.getSharesSync(InstrumentStatus.INSTRUMENT_STATUS_BASE)
                .stream()
                .filter(el -> el.getCurrency().equalsIgnoreCase("rub"))
                .filter(el -> el.getTicker().equalsIgnoreCase(ticker))
                .map(Share::getUid)
                .findFirst();
    }

    private Optional<String> getUidByIndex(final String ticker) {
        return instrumentsService.getIndicativesSync()
                .stream()
                .filter(el -> el.getTicker().equalsIgnoreCase(ticker))
                .map(IndicativeResponse::getUid)
                .findFirst();
    }

    // TODO Получение данных
//    private void TODO(ConnectTApiInvest apiInvest) {
//        InstrumentsService instrumentsService = apiInvest.getInvestApi().getInstrumentsService();
//
//
//        instrumentsService.getSharesSync(InstrumentStatus.INSTRUMENT_STATUS_BASE)
//                .stream()
//                .filter(el -> el.getCurrency().equalsIgnoreCase("rub"))
//                .forEach(el -> {
//                    System.out.println(
//                            new String(el.getName().getBytes(), StandardCharsets.UTF_8)
//                                    + " figi: " + el.getFigi()
//                                    + " ticker: " + el.getTicker()
//                                    + " company: " + el.getName()
//                                    + " currency: " + el.getCurrency()
//                                    + " inst_id :" + el.getUid());
//                });

//        instrumentsService.getIndicativesSync()
//                .stream()
//                .forEach(el -> {
//                    System.out.println(
//                            new String(el.getName().getBytes(), StandardCharsets.UTF_8)
//                                    + " figi: " + el.getFigi()
//                                    + " ticker:" + el.getTicker()
//                                    + " inst_id:" + el.getUid());
//                });

//        fetchIntervalCandlesForTimeByFigi("4821c9aa-36e8-4743-b37c-861e58581b25").forEach(
//                System.out::println
//        );

//        System.out.println(marketDataService.getClosePricesSync("4821c9aa-36e8-4743-b37c-861e58581b25"));
//        System.out.println(marketDataService.getLastTradesSync("4821c9aa-36e8-4743-b37c-861e58581b25"));
//    }
}
