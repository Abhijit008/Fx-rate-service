package com.project.example.Services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.example.Models.ConversionModel;
import com.project.example.Models.ExchangeRate;
import com.project.example.Models.HistoricalRates;
import com.project.example.Repo.ExchangeRateRepo;
import com.project.example.Repo.HistoricalRatesRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class RateFetchService {

    private final ExchangeRateRepo exchangeRateRepo;
    private final HistoricalRatesRepo historicalRatesRepo;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private static final String BASE_URL = "https://api.statistiken.bundesbank.de/rest/data/BBEX3/";

    private static final String SDMX_ACCEPT_HEADER = "application/vnd.sdmx.structure+json;version=1.0.0";

    private static final List<String> CURRENCIES_TO_FETCH = List.of(
            "AUD", "BGN", "BRL", "CAD", "CHF", "CNY", "CYP", "CZK", "DKK", "EEK", "GBP", "GRD",
            "HKD", "HRK", "HUF", "IDR", "ILS", "INR", "ISK", "JPY", "KRW", "LTL", "LVL", "MTL",
            "MXN", "MYR", "NOK", "NZD", "PHP", "PLN", "ROL", "RON", "RUB", "SEK", "SGD", "SIT",
            "SKK", "THB", "TRL", "TRY", "USD", "ZAR"
    );

    @Autowired
    public RateFetchService(ExchangeRateRepo exchangeRateRepo,HistoricalRatesRepo historicalRatesRepo) {
        this.exchangeRateRepo = exchangeRateRepo;
        this.historicalRatesRepo = historicalRatesRepo;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public void fetchAndSaveExchangeRates() {
        System.out.println("Starting to fetch exchange rates for multiple currencies...");
        for (String currencyCode : CURRENCIES_TO_FETCH) {
            String key = "D." + currencyCode + ".EUR.BB.AC.000";
            fetchRateAndSave(currencyCode, key);
        }
        System.out.println("Finished fetching exchange rates.");
    }

    private void fetchRateAndSave(String currencyCode, String key) {
        var fullUri = BASE_URL + key + "?format=sdmx_json&lang=en&detail=full&lastNObservations=1";

        try {
            var request = HttpRequest.newBuilder()
                    .uri(URI.create(fullUri))
                    .header("Accept", SDMX_ACCEPT_HEADER)
                    .GET()
                    .build();

            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("API call failed for " + currencyCode + " with status code: " + response.statusCode() + " and URI: " + fullUri);
                return;
            }

            var sdmxResponse = objectMapper.readTree(response.body());
            var rate = parseSdmxResponse(currencyCode, sdmxResponse);
            exchangeRateRepo.save(rate);
            System.out.printf("Successfully fetched and saved rate: 1 %s = %.4f EUR (Date: %s)%n",
                    rate.getSourceCurrency(), rate.getRateToEuro(), rate.getDate());

        } catch (IOException e) {
            System.err.println("Error processing rate for " + currencyCode + ": " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Fetching interrupted for " + currencyCode);
            Thread.currentThread().interrupt(); // Restore interrupted status
        } catch (RuntimeException e) {
            System.err.println("Failed to parse or save rate for " + currencyCode + ": " + e.getMessage());
        }
    }

    private ExchangeRate parseSdmxResponse(String currencyCode, JsonNode sdmxResponse) {
        try {
            JsonNode dateNode = sdmxResponse.path("data")
                    .path("structure")
                    .path("dimensions")
                    .path("observation")
                    .get(0)
                    .path("values")
                    .get(0)
                    .path("id");

            String dateString = dateNode.asText();
            var date = LocalDate.parse(dateString);

            var rateValue = sdmxResponse.path("data")
                    .path("dataSets")
                    .get(0)
                    .path("series")
                    .path("0:0:0:0:0:0")
                    .path("observations")
                    .path("0")
                    .get(0)
                    .asDouble();

            return new ExchangeRate(currencyCode, rateValue, date);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse SDMX-JSON for " + currencyCode, e);
        }
    }

    public Optional<ExchangeRate> getLatestRate(String currencyCode) {
        return exchangeRateRepo.findFirstBySourceCurrencyOrderByDateDesc(currencyCode);
    }

    public List<String> getAllAvailableCurrencies() {
        return exchangeRateRepo.findDistinctCurrencyCodes();
    }

    public List<ExchangeRate> getAllRates() {
        return exchangeRateRepo.findAll();
    }

    public ExchangeRate getRateOnDate(String currencyCode, String date) {
        ExchangeRate rate = fetchRateOnDate(currencyCode, "D." + currencyCode + ".EUR.BB.AC.000", date);
        rate.setId(1L);
        return rate;
    }

    private ExchangeRate fetchRateOnDate(String currencyCode, String key, String Date) {
        var fullUri = BASE_URL + key + "?format=sdmx_json&endPeriod=" + Date + "&detail=full&lastNObservations=1";
        // https://api.statistiken.bundesbank.de/rest/data/BBEX3/D.USD.EUR.BB.AC.000?format=sdmx_json&endPeriod=2025-10-20&detail=full&lastNObservations=1
        Double exchangeRate = null;

        ExchangeRate rate = new ExchangeRate();
        try {
            var request = HttpRequest.newBuilder()
                    .uri(URI.create(fullUri))
                    .header("Accept", SDMX_ACCEPT_HEADER)
                    .GET()
                    .build();

            var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());


            var sdmxResponse = objectMapper.readTree(response.body());
            rate = parseSdmxResponse(currencyCode, sdmxResponse);


        } catch (IOException e) {
            System.err.println("Error processing rate for " + currencyCode + ": " + e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("Fetching interrupted for " + currencyCode);
            Thread.currentThread().interrupt(); // Restore interrupted status
        } catch (RuntimeException e) {
            System.err.println("Failed to parse or save rate for " + currencyCode + ": " + e.getMessage());
        }
        return rate;
    }

    @Autowired
    FetchHistoricalRatesService fetchHistoricalRatesService;

    public void fetchHistoricalRate() throws IOException, InterruptedException {
        var fullUri = BASE_URL + "D..EUR.BB.AC.000" + "?format=sdmx_json&detail=dataonly";

        var request = HttpRequest.newBuilder()
                .uri(URI.create(fullUri))
                .header("Accept", SDMX_ACCEPT_HEADER)
                .GET()
                .build();

        var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());


        var sdmxResponse = objectMapper.readTree(response.body());
        System.out.println("Json downloaded");
         fetchHistoricalRatesService.importFromJson(sdmxResponse);
    }
    public Page<HistoricalRates> getAllData(Pageable pageable) {
        return historicalRatesRepo.findAll(pageable);
    }

    public ConversionModel getConvertedAmount(String currencyCode, String date, Double amount) throws Exception {
        ExchangeRate exchangeRate = fetchRateOnDate(currencyCode, "D." + currencyCode + ".EUR.BB.AC.000", date);
        Double rate = exchangeRate.getRateToEuro();
        if (rate == 0.0) {
            throw new IllegalArgumentException("The exchange rate cannot be zero.");
        }
        Double convertedAmount = amount/rate;
        ConversionModel conversionModel = new ConversionModel();
        conversionModel.setId(1L);
        conversionModel.setSourceCurrency(currencyCode);
        conversionModel.setRateToEuro(rate);
        conversionModel.setDate(LocalDate.parse(date));
        conversionModel.setAmount_SourceCurrency(amount);
        conversionModel.setAmount_EUR(convertedAmount);
        return conversionModel;
    }

}
