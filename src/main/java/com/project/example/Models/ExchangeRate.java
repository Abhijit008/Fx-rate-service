package com.project.example.Models;


import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.time.LocalDate;

@Entity
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sourceCurrency;

    private Double rateToEuro;

    private LocalDate date;


    public ExchangeRate(String sourceCurrency, Double rateToEuro, LocalDate date) {
        this.sourceCurrency = sourceCurrency;
        this.rateToEuro = rateToEuro;
        this.date = date;
    }

    public ExchangeRate() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(String sourceCurrency) { this.sourceCurrency = sourceCurrency; }
    public Double getRateToEuro() { return rateToEuro; }
    public void setRateToEuro(Double rateToEuro) { this.rateToEuro = rateToEuro; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
}
