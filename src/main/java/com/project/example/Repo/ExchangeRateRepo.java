package com.project.example.Repo;


import com.project.example.Models.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

    public interface ExchangeRateRepo extends JpaRepository<ExchangeRate, Long> {

        Optional<ExchangeRate> findFirstBySourceCurrencyOrderByDateDesc(String sourceCurrency);

        @Query("SELECT DISTINCT f.sourceCurrency FROM ExchangeRate f ORDER BY f.sourceCurrency")
        List<String> findDistinctCurrencyCodes();
    }

