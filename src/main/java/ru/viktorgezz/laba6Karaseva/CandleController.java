package ru.viktorgezz.laba6Karaseva;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.viktorgezz.laba6Karaseva.service.ExcelExportService;
import ru.viktorgezz.laba6Karaseva.service.HistoricalCandleMarketService;


@RestController
@RequestMapping("/candle")
@RequiredArgsConstructor
public class CandleController {

    private final HistoricalCandleMarketService historicalService;
    private final ExcelExportService exportService;

    // BBG004730RP0 - GAZP
    @GetMapping
    public ResponseEntity<byte[]> downloadCandle(
            @RequestParam final String ticker,
            @RequestParam final String index
    ) {
        byte[] file = exportService.exportCandlesToExcel(
                historicalService.fetchCandlesForLastYearByTickerCompany(ticker),
                historicalService.fetchCandlesForLastYearByIndex(index)
                );
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=%s_candles.xlsx".formatted(ticker))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }
}
