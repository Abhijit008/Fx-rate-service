package com.project.example.Services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
public class ExchangeRateFetcher {

    private final com.project.example.Services.RateFetchService rateFetchService;

    @Value("${exchange.rate.fetch.delay}")
    private long fetchDelay;

    public ExchangeRateFetcher(com.project.example.Services.RateFetchService rateFetchService) {
        this.rateFetchService = rateFetchService;
    }


    @EventListener(ApplicationReadyEvent.class)
    public void triggerFetchOnStartup() {
        System.out.println("--- Application Ready. Starting rate fetch in " + (fetchDelay/1000) + " seconds. ---");

        new Thread(() -> {
            try {
                Thread.sleep(fetchDelay);
                System.out.println("Starting Bundesbank API fetch...");
                rateFetchService.fetchAndSaveExchangeRates();
                System.out.println("Rate fetch complete. Data stored in DB.");
                rateFetchService.fetchHistoricalRate();
                System.out.println("Historical rate fetch complete. Data stored in DB.");
            } catch (InterruptedException | IOException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
}