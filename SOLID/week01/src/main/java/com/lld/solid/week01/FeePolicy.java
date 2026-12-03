package com.lld.solid.week01;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Objects;

public class FeePolicy {

    private final Clock clock;

    private static final BigDecimal WEEKEND_FEE_PERCENT = new BigDecimal("2");

    public FeePolicy(Clock clock){
        Objects.requireNonNull(clock, "clock must not be null");
        this.clock = clock;
    }

    public Money calculateFee(Money withdrawAmount){
        Objects.requireNonNull(withdrawAmount, "withdrawAmount must not be null");
        if(!withdrawAmount.isGreaterThan(Money.zero(withdrawAmount.currency()))){
            throw new IllegalArgumentException("withdrawAmount must be > 0");
        } 

        if(isWeekend()){
            return withdrawAmount.percentage(WEEKEND_FEE_PERCENT);
        }

        return Money.zero(withdrawAmount.currency());
    } 

    private boolean isWeekend(){
        DayOfWeek day = LocalDate.now(clock).getDayOfWeek();
        return (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);
    }
    
}
