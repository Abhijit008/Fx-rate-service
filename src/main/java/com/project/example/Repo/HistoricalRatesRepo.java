package com.project.example.Repo;

import com.project.example.Models.HistoricalRates;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

    @Repository
    public interface HistoricalRatesRepo extends JpaRepository<HistoricalRates, Long> {
}
