package com.project.example.Models;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.time.LocalDate;

@Entity
public class ConversionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sourceCurrency;
    private Double rateToEuro;
    private LocalDate date;
    private Double amount_sourceCurrency;
    private Double amount_EUR;

    public ConversionModel() {
    }

    public ConversionModel(String sourceCurrency, Double rateToEuro, LocalDate date,
                           Double amountSourceCurrency, Double amountEUR) {
        this.sourceCurrency = sourceCurrency;
        this.rateToEuro = rateToEuro;
        this.date = date;
        this.amount_sourceCurrency = amountSourceCurrency;
        this.amount_EUR = amountEUR;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSourceCurrency() {
        return sourceCurrency;
    }

    public void setSourceCurrency(String sourceCurrency) {
        this.sourceCurrency = sourceCurrency;
    }

    public Double getRateToEuro() {
        return rateToEuro;
    }

    public void setRateToEuro(Double rateToEuro) {
        this.rateToEuro = rateToEuro;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getAmount_SourceCurrency() {
        return amount_sourceCurrency;
    }

    public void setAmount_SourceCurrency(Double amountSourceCurrency) {
        this.amount_sourceCurrency = amountSourceCurrency;
    }

    public Double getAmount_EUR() {
        return amount_EUR;
    }

    public void setAmount_EUR(Double amountEUR) {
        this.amount_EUR = amountEUR;
    }
}
