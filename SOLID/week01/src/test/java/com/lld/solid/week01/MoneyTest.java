package com.lld.solid.week01;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.Test;

public class MoneyTest {

    private static final Currency INR = Currency.getInstance("INR");

    private static Money inr(String amount) {
        return Money.of(amount, "INR");
    }

    // --- creation ---

    @Test
    void ofCreatesMoneyWithGivenAmountAndCurrency() {
        Money money = Money.of("10.50", "INR");

        assertEquals(new BigDecimal("10.50"), money.amount());
        assertEquals(INR, money.currency());
    }

    @Test
    void zeroCreatesZeroAmount() {
        Money zero = Money.zero(INR);

        assertTrue(zero.isZero());
        assertEquals(inr("0.00"), zero);
    }

    @Test
    void rejectsNegativeAmount() {
        var ex = assertThrows(IllegalArgumentException.class, () -> inr("-0.01"));
        assertEquals("amount must be >= 0", ex.getMessage());
    }

    @Test
    void rejectsNullArguments() {
        var nullAmount = assertThrows(NullPointerException.class, () -> new Money(null, INR));
        assertEquals("amount must not be null", nullAmount.getMessage());

        var nullCurrency = assertThrows(NullPointerException.class, () -> new Money(BigDecimal.ONE, null));
        assertEquals("currency must not be null", nullCurrency.getMessage());

        var nullOfAmount = assertThrows(NullPointerException.class, () -> Money.of(null, "INR"));
        assertEquals("amount must not be null", nullOfAmount.getMessage());

        var nullOfCurrency = assertThrows(NullPointerException.class, () -> Money.of("10.00", null));
        assertEquals("currencyCode must not be null", nullOfCurrency.getMessage());
    }

    // --- scale and rounding ---

    @Test
    void normalizesScaleSoEqualValuesAreEqual() {
        assertEquals(inr("10.0"), inr("10.00"));
    }

    @Test
    void roundsHalfUp() {
        assertEquals(new BigDecimal("10.01"), inr("10.005").amount());
        assertEquals(new BigDecimal("10.00"), inr("10.004").amount());
    }

    @Test
    void usesCurrencyFractionDigits() {
        assertEquals(new BigDecimal("101"), Money.of("100.5", "JPY").amount());
    }

    // --- arithmetic ---

    @Test
    void addReturnsSumWithoutChangingOperands() {
        Money a = inr("10.00");
        Money b = inr("5.25");

        assertEquals(inr("15.25"), a.add(b));
        assertEquals(inr("10.00"), a);
        assertEquals(inr("5.25"), b);
    }

    @Test
    void subtractReturnsDifference() {
        assertEquals(inr("7.00"), inr("10.00").subtract(inr("3.00")));
    }

    @Test
    void subtractingEqualAmountGivesZero() {
        assertTrue(inr("10.00").subtract(inr("10.00")).isZero());
    }

    @Test
    void subtractRejectsOverdraft() {
        var ex = assertThrows(IllegalStateException.class,
                () -> inr("10.00").subtract(inr("10.01")));
        assertEquals("cannot subtract 10.01 from 10.00", ex.getMessage());
    }

    // --- percentage ---

    @Test
    void percentageCalculatesRoundedHalfUp() {
        assertEquals(inr("0.21"), inr("10.25").percentage(new BigDecimal("2")));
        assertEquals(inr("0.00"), inr("0.10").percentage(new BigDecimal("2")));
    }

    @Test
    void percentageRejectsNullOrNegative() {
        var nullEx = assertThrows(NullPointerException.class, () -> inr("10.00").percentage(null));
        assertEquals("percentage must not be null", nullEx.getMessage());

        var negEx = assertThrows(IllegalArgumentException.class, () -> inr("10.00").percentage(new BigDecimal("-1")));
        assertEquals("percentage must be >= 0", negEx.getMessage());
    }

    // --- comparisons ---

    @Test
    void isGreaterThanIsStrict() {
        assertTrue(inr("10.01").isGreaterThan(inr("10.00")));
        assertFalse(inr("10.00").isGreaterThan(inr("10.00")));
        assertFalse(inr("9.99").isGreaterThan(inr("10.00")));
    }

    @Test
    void isZeroIsFalseForPositiveAmount() {
        assertFalse(inr("0.01").isZero());
    }

    // --- currency integrity ---

    @Test
    void rejectsMismatchedCurrencies() {
        Money rupees = inr("10.00");
        Money dollars = Money.of("10.00", "USD");

        var addEx = assertThrows(IllegalArgumentException.class, () -> rupees.add(dollars));
        assertEquals("currency mismatch: INR vs USD", addEx.getMessage());

        var subEx = assertThrows(IllegalArgumentException.class, () -> rupees.subtract(dollars));
        assertEquals("currency mismatch: INR vs USD", subEx.getMessage());

        var cmpEx = assertThrows(IllegalArgumentException.class, () -> rupees.isGreaterThan(dollars));
        assertEquals("currency mismatch: INR vs USD", cmpEx.getMessage());
    }
}