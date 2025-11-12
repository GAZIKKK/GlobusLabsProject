package com.example.scheduler;

import com.example.service.CurrencyRateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CurrencyRateScheduler {

    @Autowired
    private CurrencyRateService currencyRateService;

    @Scheduled(fixedRate = 24 * 60 * 60 * 1000)
    public void fakeUpdateRates() {
        try {
            currencyRateService.fakeUpdateRates();
            System.out.println("Фейковое обновление курсов завершено успешно");
        } catch (Exception e) {
            System.err.println("Фейковое обновление не удалось: " + e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 12 * * ?")
    public void realUpdateRates() {
        try {
            currencyRateService.updateRatesFromCbr();
            System.out.println("Реальное обновление курсов из ЦБ завершено успешно");
        } catch (Exception e) {
            System.err.println("Реальное обновление не удалось: " + e.getMessage());
        }
    }
}