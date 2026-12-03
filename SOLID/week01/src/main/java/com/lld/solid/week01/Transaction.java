package com.lld.solid.week01;

import java.time.Instant;
import java.util.Objects;

public record Transaction(
    String transactionId,
    TransactionType type,
    Money amount,
    Money fee,
    Money moneyAfter,
    Instant timestamp
){
     public Transaction{
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(fee, "fee must not be null");
        Objects.requireNonNull(moneyAfter, "moneyAfter must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        if(transactionId.isBlank()){
            throw new IllegalArgumentException("transactionId must not be blank");
        }

    }
}
