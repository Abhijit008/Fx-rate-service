package com.project.example.Services;

import com.fasterxml.jackson.databind.JsonNode;
import com.project.example.Models.HistoricalRates;
import com.project.example.Repo.HistoricalRatesRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Iterator;
import java.util.Map;

@Service
public class FetchHistoricalRatesService {

    @Autowired
    HistoricalRatesRepo historicalRatesRepo;

    public void importFromJson(JsonNode root) {
        JsonNode datesNode = root
                .path("data")
                .path("structure")
                .path("dimensions")
                .path("observation")
                .get(0)
                .path("values");

        JsonNode currenciesNode = root
                .path("data")
                .path("structure")
                .path("dimensions")
                .path("series")
                .get(1)
                .path("values");

        JsonNode seriesNode = root
                .path("data")
                .path("dataSets")
                .get(0)
                .path("series");

        Iterator<Map.Entry<String, JsonNode>> fields = seriesNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> entry = fields.next();

            String seriesKey = entry.getKey();
            JsonNode observationsNode = entry.getValue().path("observations");

            String[] keyParts = seriesKey.split(":");
            int currencyIndex = Integer.parseInt(keyParts[1]);

            String currency = currenciesNode.get(currencyIndex).path("id").asText();

            for (Iterator<String> it = observationsNode.fieldNames(); it.hasNext(); ) {
                String dateIndex = it.next();

                JsonNode obsValue = observationsNode.get(dateIndex).get(0);

                if (obsValue.isNull()) {
                    continue;
                }

                double rate = obsValue.asDouble();
                String dateString = datesNode.get(Integer.parseInt(dateIndex)).path("id").asText();

                HistoricalRates rateEntity = new HistoricalRates();
                rateEntity.setBaseCurrency(currency);
                rateEntity.setDate(LocalDate.parse(dateString));
                rateEntity.setRate(rate);
                rateEntity.setReferenceCurrency("EUR");

                historicalRatesRepo.save(rateEntity);
            }
        }
        System.out.println("Saved to DB function");

    }
}


