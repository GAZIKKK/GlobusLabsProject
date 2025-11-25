package com.example.service;

import com.example.dto.CurrencyRateRequest;
import com.example.dto.CurrencyRateResponse;
import com.example.entity.CurrencyRate;
import com.example.exception.CurrencyRateAlreadyExistsException;
import com.example.exception.CurrencyRateNotFoundException;
import com.example.repository.CurrencyRateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CurrencyRateService {

    private final CurrencyRateRepository currencyRateRepository;
    private final CbrCurrencyService cbrCurrencyService;
    private final CurrencyRateEventPublisher eventPublisher;

    public CurrencyRateService(CurrencyRateRepository currencyRateRepository,
                               CbrCurrencyService cbrCurrencyService, CurrencyRateEventPublisher eventPublisher) {
        this.currencyRateRepository = currencyRateRepository;
        this.cbrCurrencyService = cbrCurrencyService;
        this.eventPublisher = eventPublisher;
    }

    public List<CurrencyRateResponse> getAllRates() {
        return currencyRateRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public CurrencyRateResponse getRateByCode(String currencyCode) {
        CurrencyRate rate = currencyRateRepository.findByCurrencyCode(currencyCode.toUpperCase())
                .orElseThrow(() -> new CurrencyRateNotFoundException(
                        "Курс валюты не найден для кода: " + currencyCode));
        return convertToResponse(rate);
    }

    public CurrencyRateResponse createRate(CurrencyRateRequest request) {
        String currencyCode = request.getCurrencyCode().toUpperCase();

        if (currencyRateRepository.existsByCurrencyCode(currencyCode)) {
            throw new CurrencyRateAlreadyExistsException(
                    "Курс валюты уже существует для кода: " + currencyCode);
        }

        CurrencyRate rate = new CurrencyRate(
                currencyCode,
                request.getCurrencyName(),
                request.getRate(),
                request.getNominal()
        );

        CurrencyRate saved = currencyRateRepository.save(rate);
        return convertToResponse(saved);
    }

    public CurrencyRateResponse updateRate(String currencyCode, CurrencyRateRequest request) {
        CurrencyRate existingRate = currencyRateRepository.findByCurrencyCode(currencyCode.toUpperCase())
                .orElseThrow(() -> new CurrencyRateNotFoundException(
                        "Курс валюты не найден для кода: " + currencyCode));

        existingRate.setCurrencyName(request.getCurrencyName());
        existingRate.setRate(request.getRate());
        existingRate.setNominal(request.getNominal());
        existingRate.setLastUpdated(LocalDateTime.now());

        CurrencyRate updated = currencyRateRepository.save(existingRate);
        return convertToResponse(updated);
    }

    public void deleteRate(String currencyCode) {
        if (!currencyRateRepository.existsByCurrencyCode(currencyCode.toUpperCase())) {
            throw new CurrencyRateNotFoundException(
                    "Курс валюты не найден для кода: " + currencyCode);
        }
        currencyRateRepository.deleteByCurrencyCode(currencyCode.toUpperCase());
    }

    public void updateRatesFromCbr() {
        List<CurrencyRate> currentRates = cbrCurrencyService.getCurrentRates();

        for (CurrencyRate newRate : currentRates) {
            currencyRateRepository.findByCurrencyCode(newRate.getCurrencyCode())
                    .ifPresentOrElse(
                            existing -> {
                                existing.setRate(newRate.getRate());
                                existing.setNominal(newRate.getNominal());
                                existing.setLastUpdated(LocalDateTime.now());
                                currencyRateRepository.save(existing);
                            },
                            () -> currencyRateRepository.save(newRate)
                    );
        }
    }

    public void fakeUpdateRates() {
        System.out.println("Фейковое обновление выполнено в: " + LocalDateTime.now());
    }

    private CurrencyRateResponse convertToResponse(CurrencyRate rate) {
        return new CurrencyRateResponse(
                rate.getId(),
                rate.getCurrencyCode(),
                rate.getCurrencyName(),
                rate.getRate(),
                rate.getNominal(),
                rate.getLastUpdated()
        );
    }
}