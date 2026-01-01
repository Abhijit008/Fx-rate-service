package com.crewmeister.cmcodingchallenge;


import com.crewmeister.cmcodingchallenge.Models.ExchangeRate;
import com.crewmeister.cmcodingchallenge.Models.HistoricalRates;
import com.crewmeister.cmcodingchallenge.Repo.ExchangeRateRepo;
import com.crewmeister.cmcodingchallenge.Repo.HistoricalRatesRepo;
import com.crewmeister.cmcodingchallenge.Services.FetchHistoricalRatesService;
import com.crewmeister.cmcodingchallenge.Services.RateFetchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils; // For setting private fields

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateFetchServiceTest {

    @Mock
    private ExchangeRateRepo exchangeRateRepo;
    @Mock
    private HistoricalRatesRepo historicalRatesRepo;
    @Mock
    private FetchHistoricalRatesService fetchHistoricalRatesService;

    @Mock
    private HttpClient mockHttpClient;

    @InjectMocks
    private RateFetchService rateFetchService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private HttpResponse<String> mockHttpResponse;

    private final String USD_RATE_KEY = "D.USD.EUR.BB.AC.000";
    private final String MOCK_DATE = "2025-10-20";
    private final double MOCK_RATE_TO_EURO = 0.93; // 1 USD = 0.93 EUR

    @BeforeEach
    void setUp() throws Exception {
        ReflectionTestUtils.setField(rateFetchService, "httpClient", mockHttpClient);
        ReflectionTestUtils.setField(rateFetchService, "objectMapper", objectMapper);
    }

    private String getMockSdmxResponse(String date, double rate) {
                return "{" +
                "\"data\": {" +
                "\"structure\": {" +
                "\"dimensions\": {" +
                "\"observation\": [" +
                "{" +
                "\"values\": [" +
                "{\"id\": \"" + date + "\"}" + // Mock Date
                "]" +
                "}" +
                "]" +
                "}," +
                "\"dataSets\": [" +
                "{" +
                "\"series\": {" +
                "\"0:0:0:0:0:0\": {" +
                "\"observations\": {" +
                "\"0\": [ " + rate + ", \"something_else\"]" + // Mock Rate
                "}" +
                "}" +
                "}" +
                "}" +
                "]" +
                "}" +
                "}";
    }

    @Test
    void getLatestRate_ShouldReturnOptionalExchangeRate() {
        String currency = "USD";
        ExchangeRate expectedRate = new ExchangeRate(currency, MOCK_RATE_TO_EURO, LocalDate.now());
        when(exchangeRateRepo.findFirstBySourceCurrencyOrderByDateDesc(currency))
                .thenReturn(Optional.of(expectedRate));

        Optional<ExchangeRate> result = rateFetchService.getLatestRate(currency);

        assertTrue(result.isPresent());
        assertEquals(expectedRate, result.get());
        verify(exchangeRateRepo, times(1)).findFirstBySourceCurrencyOrderByDateDesc(currency);
    }

    @Test
    void getAllAvailableCurrencies_ShouldReturnListOfStrings() {
        List<String> expectedList = List.of("USD", "EUR", "GBP");
        when(exchangeRateRepo.findDistinctCurrencyCodes()).thenReturn(expectedList);

        List<String> result = rateFetchService.getAllAvailableCurrencies();

        assertEquals(expectedList, result);
        verify(exchangeRateRepo, times(1)).findDistinctCurrencyCodes();
    }

    @Test
    void getAllRates_ShouldReturnListOfExchangeRates() {
        List<ExchangeRate> expectedRates = List.of(
                new ExchangeRate("USD", 0.93, LocalDate.now()),
                new ExchangeRate("GBP", 1.17, LocalDate.now())
        );
        when(exchangeRateRepo.findAll()).thenReturn(expectedRates);

        List<ExchangeRate> result = rateFetchService.getAllRates();

        assertEquals(expectedRates.size(), result.size());
        verify(exchangeRateRepo, times(1)).findAll();
    }


    @Test
    void getAllData_ShouldReturnPageOfHistoricalRates() {
        Pageable pageable = Mockito.mock(Pageable.class);
        List<HistoricalRates> rates = List.of(new HistoricalRates(), new HistoricalRates());
        Page<HistoricalRates> expectedPage = new PageImpl<>(rates, pageable, rates.size());

        when(historicalRatesRepo.findAll(pageable)).thenReturn(expectedPage);

        Page<HistoricalRates> result = rateFetchService.getAllData(pageable);

        assertEquals(expectedPage, result);
        verify(historicalRatesRepo, times(1)).findAll(pageable);
    }
}
