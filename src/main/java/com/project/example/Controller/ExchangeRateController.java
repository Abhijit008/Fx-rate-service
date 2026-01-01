package com.project.example.Controller;

import com.project.example.Models.ConversionModel;
import com.project.example.Models.ExchangeRate;
import com.project.example.Models.HistoricalRates;
import com.project.example.Services.RateFetchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


    @RestController
    @RequestMapping("/fxrate")
    public class ExchangeRateController {

        @Autowired
        public RateFetchService rateFetchService;

        public ExchangeRateController(RateFetchService rateFetchService) {
            this.rateFetchService = rateFetchService;
        }

        // Story 1: Get list of all available currencies
        @GetMapping("/currencies")
        public ResponseEntity<List<String>> getAvailableCurrencies() {
            return ResponseEntity.ok(rateFetchService.getAllAvailableCurrencies());
        }

        // Story 2
        @GetMapping("/Historicalrates")
        public ResponseEntity<Page<HistoricalRates>> getAllData(
                @RequestParam(defaultValue = "0") int page, // Default to the first page (0)
                @RequestParam(defaultValue = "100") int size, // Default page size to 100
                @RequestParam(defaultValue = "id") String sortBy
        ){
            Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
            Page<HistoricalRates> ratesPage = rateFetchService.getAllData(pageable);
            return ResponseEntity.ok(ratesPage);
        }

        // Story 3
        @GetMapping("/exchange-rate-specficdate") // 3. Maps HTTP GET requests to this path
        public ExchangeRate getRate(
                @RequestParam(name = "currency", required = true) String currencyCode,
                @RequestParam(name = "date", required = true) String date
        ) {
            return rateFetchService.getRateOnDate(currencyCode,date);
        }

        // Story 4
        @GetMapping("/conversion")
        public ConversionModel getConvertedAmount(
                @RequestParam(name = "currency") String currencyCode,
                @RequestParam(name = "date") String date,
                @RequestParam(name = "Amount") Double Amount
                ) throws Exception {
            return rateFetchService.getConvertedAmount(currencyCode,date,Amount);
        }

        // get latest rate of all currency
        @GetMapping("/rates")
        public ResponseEntity<List<ExchangeRate>> getAllRates() {
            return ResponseEntity.ok(rateFetchService.getAllRates());
        }

}
