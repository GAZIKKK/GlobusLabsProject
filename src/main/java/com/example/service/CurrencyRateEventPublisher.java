package com.example.service;

import com.example.kafka.CurrencyRateUpdatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import com.example.entity.CurrencyRate;

import java.time.LocalDateTime;

@Service
public class CurrencyRateEventPublisher {

    private static final String TOPIC = "currency-rate-updated";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CurrencyRateEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(CurrencyRate rate, String source) {
        CurrencyRateUpdatedEvent event = new CurrencyRateUpdatedEvent(
                rate.getCurrencyCode(),
                rate.getCurrencyName(),
                rate.getRate(),
                rate.getNominal(),
                source,
                LocalDateTime.now()
        );

        kafkaTemplate.send(TOPIC, rate.getCurrencyCode(), event);
    }
}