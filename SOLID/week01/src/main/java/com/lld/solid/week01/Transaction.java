package com.lld.solid.week01;

import java.time.Instant;

public record Transaction(
    String transactionId,
    TransactionType type,
    Money amount,
    Money fee,
    Money moneyAfter,
    Instant timestamp
){

}
