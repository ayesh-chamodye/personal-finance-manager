package com.finance.manager.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Component
public class CurrencyConversionUtil {

    private static final Map<String, BigDecimal> EXCHANGE_RATES = Map.of(
            "USD_EUR", new BigDecimal("0.92"),
            "USD_GBP", new BigDecimal("0.79"),
            "USD_JPY", new BigDecimal("149.50"),
            "EUR_USD", new BigDecimal("1.087"),
            "GBP_USD", new BigDecimal("1.266"),
            "JPY_USD", new BigDecimal("0.00669")
    );

    public BigDecimal convert(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return amount;
        }
        String key = fromCurrency.toUpperCase() + "_" + toCurrency.toUpperCase();
        BigDecimal rate = EXCHANGE_RATES.get(key);
        if (rate == null) {
            throw new RuntimeException("Unsupported currency conversion: " + fromCurrency + " to " + toCurrency);
        }
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
