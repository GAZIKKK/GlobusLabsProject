package com.example.kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CurrencyRateUpdatedEvent(
        String currencyCode,
        String currencyName,
        BigDecimal rate,
        Integer nominal,
        String source,
        LocalDateTime updatedAt
) {}