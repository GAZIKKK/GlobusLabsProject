package com.example.controller;

import com.example.dto.CurrencyRateRequest;
import com.example.dto.CurrencyRateResponse;
import com.example.service.CurrencyRateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/currency-rates")
public class CurrencyRateController {

    @Autowired
    private CurrencyRateService currencyRateService;

    @GetMapping("/{currencyCode}")
    public ResponseEntity<CurrencyRateResponse> getRateByCode(@PathVariable String currencyCode) {
        CurrencyRateResponse rate = currencyRateService.getRateByCode(currencyCode);
        return ResponseEntity.ok(rate);
    }

    @PostMapping
    public ResponseEntity<CurrencyRateResponse> createRate(@Valid @RequestBody CurrencyRateRequest request) {
        CurrencyRateResponse created = currencyRateService.createRate(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{currencyCode}")
    public ResponseEntity<CurrencyRateResponse> updateRate(
            @PathVariable String currencyCode,
            @Valid @RequestBody CurrencyRateRequest request) {
        CurrencyRateResponse updated = currencyRateService.updateRate(currencyCode, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{currencyCode}")
    public ResponseEntity<Void> deleteRate(@PathVariable String currencyCode) {
        currencyRateService.deleteRate(currencyCode);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/test")
    public String test() {
        return "Контроллер работает!";
    }

    @GetMapping("/trigger-cbr-update")
    public ResponseEntity<String> triggerCbrUpdate() {
        try {
            currencyRateService.updateRatesFromCbr();
            return ResponseEntity.ok("Обновление из ЦБ выполнено");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }
}
