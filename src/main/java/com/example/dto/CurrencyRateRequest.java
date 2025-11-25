package com.example.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class CurrencyRateRequest {

    @NotBlank(message = "Код валюты обязателен")
    @Size(min = 3, max = 3, message = "Код валюты должен быть 3 символа")
    private String currencyCode;

    @NotBlank(message = "Название валюты обязательно")
    private String currencyName;

    @NotNull(message = "Курс обязателен")
    @DecimalMin(value = "0.0", inclusive = false, message = "Курс должен быть положительным")
    private BigDecimal rate;

    @NotNull(message = "Номинал обязателен")
    private Integer nominal;

    // Геттеры и сеттеры
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }

    public String getCurrencyName() { return currencyName; }
    public void setCurrencyName(String currencyName) { this.currencyName = currencyName; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }

    public Integer getNominal() { return nominal; }
    public void setNominal(Integer nominal) { this.nominal = nominal; }
}