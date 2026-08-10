package com.finance.manager;

import com.finance.manager.util.CurrencyConversionUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class CurrencyConversionUtilTest {

    private final CurrencyConversionUtil currencyConversionUtil = new CurrencyConversionUtil();

    @Test
    public void currencyConversionWorks() {
        BigDecimal result = currencyConversionUtil.convert(new BigDecimal("100"), "USD", "EUR");
        assertEquals(new BigDecimal("92.00"), result);
    }

    @Test
    public void sameCurrencyConversionReturnsSameAmount() {
        BigDecimal result = currencyConversionUtil.convert(new BigDecimal("100"), "USD", "USD");
        assertEquals(new BigDecimal("100"), result);
    }
}
