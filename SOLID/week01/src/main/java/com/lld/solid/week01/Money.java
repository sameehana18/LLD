package com.lld.solid.week01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public record Money(BigDecimal amount, Currency currency){ 

    public Money{
        Objects.requireNonNull(amount, "amount must not be null");
        if(amount.signum() < 0) throw new IllegalArgumentException("amount must be >= 0");
        Objects.requireNonNull(currency, "currency must not be null");
        amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.HALF_UP);
    }

    public static Money of(String amount, String currencyCode){
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currencyCode, "currencyCode must not be null");
        return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
    }

    public static Money zero(Currency currency){
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money add(Money other){
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money subtract(Money other){
        requireSameCurrency(other);

        if(other.isGreaterThan(this)){
            throw new IllegalStateException("cannot subtract " + other.amount + " from " + amount);
        }

        // at this point, other.amount is <= amount
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money percentage(BigDecimal percentage){
        Objects.requireNonNull(percentage, "percentage must not be null");
        if(percentage.signum() < 0)
            throw new IllegalArgumentException("percentage must be >= 0");

        BigDecimal feeAmount = amount
            .multiply(percentage)
            .divide(BigDecimal.valueOf(100), currency.getDefaultFractionDigits(), RoundingMode.HALF_UP);

        return new Money(feeAmount, currency);
    }

    public boolean isGreaterThan(Money other){
        requireSameCurrency(other);

        return amount.compareTo(other.amount) > 0;
    }

    public boolean isZero(){
        requireSameCurrency(this);
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    private void requireSameCurrency(Money other){
        Objects.requireNonNull(other, "other must not be null");
        if(!currency.equals(other.currency)){
            throw new IllegalArgumentException("currency mismatch: " + currency + " vs " + other.currency);
        }
    }
}

