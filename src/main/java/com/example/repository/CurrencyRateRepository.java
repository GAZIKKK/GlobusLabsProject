package com.example.repository;

import com.example.entity.CurrencyRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CurrencyRateRepository extends JpaRepository<CurrencyRate, Long> {

    Optional<CurrencyRate> findByCurrencyCode(String currencyCode);

    boolean existsByCurrencyCode(String currencyCode);

    void deleteByCurrencyCode(String currencyCode);
}