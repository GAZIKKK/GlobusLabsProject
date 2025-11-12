package com.example.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CurrencyRateResponse {
    private Long id;
    private String currencyCode;
    private String currencyName;
    private BigDecimal rate;
    private Integer nominal;
    private LocalDateTime lastUpdated;

    public CurrencyRateResponse() {}

    public CurrencyRateResponse(Long id, String currencyCode, String currencyName,
                                BigDecimal rate, Integer nominal, LocalDateTime lastUpdated) {
        this.id = id;
        this.currencyCode = currencyCode;
        this.currencyName = currencyName;
        this.rate = rate;
        this.nominal = nominal;
        this.lastUpdated = lastUpdated;
    }

    // Геттеры
    public Long getId() { return id; }
    public String getCurrencyCode() { return currencyCode; }
    public String getCurrencyName() { return currencyName; }
    public BigDecimal getRate() { return rate; }
    public Integer getNominal() { return nominal; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
}