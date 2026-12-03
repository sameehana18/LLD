package com.lld.solid.week01;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class TransactionTest {

    private static final Money TEN_USD = Money.of("10.00", "USD");
    private static final Money ZERO_USD = Money.of("0.00", "USD");
    private static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");

    @Test
    void constructsValidTransaction() {
        Transaction tx = new Transaction("tx-1", TransactionType.DEPOSIT, TEN_USD, ZERO_USD, TEN_USD, NOW);

        assertEquals("tx-1", tx.transactionId());
        assertEquals(TransactionType.DEPOSIT, tx.type());
        assertEquals(TEN_USD, tx.amount());
        assertEquals(ZERO_USD, tx.fee());
        assertEquals(TEN_USD, tx.moneyAfter());
        assertEquals(NOW, tx.timestamp());
    }

    @Test
    void rejectsNullOrBlankFields() {
        assertThrows(NullPointerException.class,
                () -> new Transaction(null, TransactionType.DEPOSIT, TEN_USD, ZERO_USD, TEN_USD, NOW));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("", TransactionType.DEPOSIT, TEN_USD, ZERO_USD, TEN_USD, NOW));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("   ", TransactionType.DEPOSIT, TEN_USD, ZERO_USD, TEN_USD, NOW));
        assertThrows(NullPointerException.class,
                () -> new Transaction("tx-1", null, TEN_USD, ZERO_USD, TEN_USD, NOW));
        assertThrows(NullPointerException.class,
                () -> new Transaction("tx-1", TransactionType.DEPOSIT, null, ZERO_USD, TEN_USD, NOW));
        assertThrows(NullPointerException.class,
                () -> new Transaction("tx-1", TransactionType.DEPOSIT, TEN_USD, null, TEN_USD, NOW));
        assertThrows(NullPointerException.class,
                () -> new Transaction("tx-1", TransactionType.DEPOSIT, TEN_USD, ZERO_USD, null, NOW));
        assertThrows(NullPointerException.class,
                () -> new Transaction("tx-1", TransactionType.DEPOSIT, TEN_USD, ZERO_USD, TEN_USD, null));
    }
}
