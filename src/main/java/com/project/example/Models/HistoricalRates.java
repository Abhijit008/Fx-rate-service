package com.project.example.Models;


import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDate;


    @Entity
    @Table(name = "Historical_rates")
    public class HistoricalRates {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private LocalDate date;
        private String baseCurrency;     // e.g., AUD, USD
        private String referenceCurrency; // e.g., EUR (fixed in your file)
        private Double rate;

        public HistoricalRates() {}

        public HistoricalRates(LocalDate date, String baseCurrency, String referenceCurrency, Double rate) {
            this.date = date;
            this.baseCurrency = baseCurrency;
            this.referenceCurrency = referenceCurrency;
            this.rate = rate;
        }

        public Long getId() {
            return id;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getBaseCurrency() {
            return baseCurrency;
        }

        public String getReferenceCurrency() {
            return referenceCurrency;
        }

        public Double getRate() {
            return rate;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public void setBaseCurrency(String baseCurrency) {
            this.baseCurrency = baseCurrency;
        }

        public void setReferenceCurrency(String referenceCurrency) {
            this.referenceCurrency = referenceCurrency;
        }

        public void setRate(Double rate) {
            this.rate = rate;
        }

    }

