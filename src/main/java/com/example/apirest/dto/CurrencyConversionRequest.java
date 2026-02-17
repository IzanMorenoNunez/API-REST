package com.example.apirest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public class CurrencyConversionRequest {

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$", message = "sourceCurrency must be a 3-letter ISO code")
    private String sourceCurrency;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$", message = "targetCurrency must be a 3-letter ISO code")
    private String targetCurrency;

    @NotNull
    @DecimalMin(value = "0.0001", message = "sourceAmount must be greater than 0")
    private BigDecimal sourceAmount;

    @NotNull
    @DecimalMin(value = "0.000001", message = "exchangeRate must be greater than 0")
    private BigDecimal exchangeRate;

    public String getSourceCurrency() {
        return sourceCurrency;
    }

    public void setSourceCurrency(String sourceCurrency) {
        this.sourceCurrency = sourceCurrency;
    }

    public String getTargetCurrency() {
        return targetCurrency;
    }

    public void setTargetCurrency(String targetCurrency) {
        this.targetCurrency = targetCurrency;
    }

    public BigDecimal getSourceAmount() {
        return sourceAmount;
    }

    public void setSourceAmount(BigDecimal sourceAmount) {
        this.sourceAmount = sourceAmount;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }
}
