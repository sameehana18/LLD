package com.lld.solid.week01;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class FeePolicyTest {

    private static final Currency USD = Currency.getInstance("USD");
    // 2026-12-04 is Friday, 2026-12-05 is Saturday, 2026-12-06 is Sunday, 2026-12-07 is Monday
    private static final Clock WEEKDAY_CLOCK = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);
    private static final Clock SATURDAY_CLOCK = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
    private static final Clock SUNDAY_CLOCK = Clock.fixed(Instant.parse("2026-12-06T10:00:00Z"), ZoneOffset.UTC);

    @Test
    void constructorRejectsNullClock() {
        assertThrows(NullPointerException.class, () -> new FeePolicy(null));
    }

    @Test
    void calculateFeeRejectsNullOrZeroAmount() {
        FeePolicy policy = new FeePolicy(WEEKDAY_CLOCK);

        assertThrows(NullPointerException.class, () -> policy.calculateFee(null));
        assertThrows(IllegalArgumentException.class, () -> policy.calculateFee(Money.zero(USD)));
    }

    @Test
    void weekdayFeeIsZero() {
        FeePolicy policy = new FeePolicy(WEEKDAY_CLOCK);

        assertEquals(Money.zero(USD), policy.calculateFee(Money.of("100.00", "USD")));
    }

    @Test
    void weekendFeeIsTwoPercentRoundedHalfUp() {
        FeePolicy saturdayPolicy = new FeePolicy(SATURDAY_CLOCK);
        FeePolicy sundayPolicy = new FeePolicy(SUNDAY_CLOCK);

        assertEquals(Money.of("0.21", "USD"), saturdayPolicy.calculateFee(Money.of("10.25", "USD")));
        assertEquals(Money.of("2.00", "USD"), sundayPolicy.calculateFee(Money.of("100.00", "USD")));
    }
}
