package com.lld.solid.week01;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WalletTest {

    private static final Currency USD = Currency.getInstance("USD");

    // 2026-12-04 is Friday (weekday), 2026-12-05 is Saturday (weekend)
    private static final Instant WEEKDAY_INSTANT = Instant.parse("2026-12-04T10:00:00Z");
    private static final Instant WEEKEND_INSTANT = Instant.parse("2026-12-05T10:00:00Z");

    private static final Clock WEEKDAY_CLOCK = Clock.fixed(WEEKDAY_INSTANT, ZoneOffset.UTC);
    private static final Clock WEEKEND_CLOCK = Clock.fixed(WEEKEND_INSTANT, ZoneOffset.UTC);

    private static Wallet newWeekdayWallet(String id) {
        return new Wallet(id, USD, new FeePolicy(WEEKDAY_CLOCK), WEEKDAY_CLOCK);
    }

    private static Wallet newWeekendWallet(String id) {
        return new Wallet(id, USD, new FeePolicy(WEEKEND_CLOCK), WEEKEND_CLOCK);
    }

    // --- Happy Paths (DESIGN.md #1 - #6) ---

    @Test
    void depositIncreasesBalanceAndAppendsTransaction() {
        Wallet wallet = newWeekdayWallet("w-1");

        Money returnedBalance = wallet.deposit(Money.of("50.00", "USD"));

        assertEquals(Money.of("50.00", "USD"), returnedBalance);
        assertEquals(Money.of("50.00", "USD"), wallet.getBalance());

        List<Transaction> txs = wallet.getTransactions();
        assertEquals(1, txs.size());
        Transaction tx = txs.get(0);
        assertNotNull(tx.transactionId());
        assertFalse(tx.transactionId().isBlank());
        assertEquals(TransactionType.DEPOSIT, tx.type());
        assertEquals(Money.of("50.00", "USD"), tx.amount());
        assertEquals(Money.zero(USD), tx.fee());
        assertEquals(Money.of("50.00", "USD"), tx.moneyAfter());
        assertEquals(WEEKDAY_INSTANT, tx.timestamp());
    }

    @Test
    void weekdayWithdrawalDeductsExactAmountWithZeroFee() {
        Wallet wallet = newWeekdayWallet("w-1");
        wallet.deposit(Money.of("100.00", "USD"));

        Money returnedBalance = wallet.withdraw(Money.of("40.00", "USD"));

        assertEquals(Money.of("60.00", "USD"), returnedBalance);
        assertEquals(Money.of("60.00", "USD"), wallet.getBalance());

        List<Transaction> txs = wallet.getTransactions();
        assertEquals(2, txs.size());
        Transaction tx = txs.get(1);
        assertEquals(TransactionType.WITHDRAWAL, tx.type());
        assertEquals(Money.of("40.00", "USD"), tx.amount());
        assertEquals(Money.zero(USD), tx.fee());
        assertEquals(Money.of("60.00", "USD"), tx.moneyAfter());
        assertEquals(WEEKDAY_INSTANT, tx.timestamp());
    }

    @Test
    void weekendWithdrawalDeductsAmountPlusTwoPercentFeeRoundedHalfUp() {
        Wallet wallet = newWeekendWallet("w-1");
        wallet.deposit(Money.of("20.00", "USD"));

        Money returnedBalance = wallet.withdraw(Money.of("10.25", "USD"));

        // 10.25 + 0.21 (2% HALF_UP) = 10.46; 20.00 - 10.46 = 9.54
        assertEquals(Money.of("9.54", "USD"), returnedBalance);
        assertEquals(Money.of("9.54", "USD"), wallet.getBalance());

        Transaction tx = wallet.getTransactions().get(1);
        assertEquals(TransactionType.WITHDRAWAL, tx.type());
        assertEquals(Money.of("10.25", "USD"), tx.amount());
        assertEquals(Money.of("0.21", "USD"), tx.fee());
        assertEquals(Money.of("9.54", "USD"), tx.moneyAfter());
        assertEquals(WEEKEND_INSTANT, tx.timestamp());
    }

    @Test
    void exactBalanceBoundarySucceedsAndLeavesZero() {
        Wallet weekdayWallet = newWeekdayWallet("w-weekday");
        weekdayWallet.deposit(Money.of("50.00", "USD"));
        assertEquals(Money.zero(USD), weekdayWallet.withdraw(Money.of("50.00", "USD")));
        assertEquals(Money.zero(USD), weekdayWallet.getBalance());

        Wallet weekendWallet = newWeekendWallet("w-weekend");
        // 10.25 + 0.21 fee = 10.46 exact balance
        weekendWallet.deposit(Money.of("10.46", "USD"));
        assertEquals(Money.zero(USD), weekendWallet.withdraw(Money.of("10.25", "USD")));
        assertEquals(Money.zero(USD), weekendWallet.getBalance());
    }

    @Test
    void findTransactionByIdReturnsMatchOrEmpty() {
        Wallet wallet = newWeekdayWallet("w-1");
        wallet.deposit(Money.of("25.00", "USD"));
        Transaction recorded = wallet.getTransactions().get(0);

        Optional<Transaction> found = wallet.findTransactionById(recorded.transactionId());
        assertTrue(found.isPresent());
        assertEquals(recorded, found.get());

        assertEquals(Optional.empty(), wallet.findTransactionById("non-existent-id"));
    }

    @Test
    void findTransactionByIdRejectsNullOrBlank() {
        Wallet wallet = newWeekdayWallet("w-1");

        var nullEx = assertThrows(NullPointerException.class, () -> wallet.findTransactionById(null));
        assertEquals("transactionId must not be null", nullEx.getMessage());

        var emptyEx = assertThrows(IllegalArgumentException.class, () -> wallet.findTransactionById(""));
        assertEquals("transactionId must not be blank", emptyEx.getMessage());

        var blankEx = assertThrows(IllegalArgumentException.class, () -> wallet.findTransactionById("   "));
        assertEquals("transactionId must not be blank", blankEx.getMessage());
    }

    @Test
    void equalityAndHashCodeMatchSolelyByWalletIdEvenAfterBalanceChanges() {
        Wallet first = newWeekdayWallet("wallet-123");
        Wallet second = newWeekendWallet("wallet-123");
        Wallet different = newWeekdayWallet("wallet-999");

        first.deposit(Money.of("100.00", "USD"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, different);
    }

    // --- Construction & Input Failures (DESIGN.md #8 - #9) ---

    @Test
    void constructorRejectsInvalidArguments() {
        FeePolicy policy = new FeePolicy(WEEKDAY_CLOCK);

        assertEquals("walletId must not be null",
                assertThrows(NullPointerException.class, () -> new Wallet(null, USD, policy, WEEKDAY_CLOCK)).getMessage());
        assertEquals("walletId must not be blank",
                assertThrows(IllegalArgumentException.class, () -> new Wallet("", USD, policy, WEEKDAY_CLOCK)).getMessage());
        assertEquals("walletId must not be blank",
                assertThrows(IllegalArgumentException.class, () -> new Wallet("   ", USD, policy, WEEKDAY_CLOCK)).getMessage());
        assertEquals("currency must not be null",
                assertThrows(NullPointerException.class, () -> new Wallet("w-1", null, policy, WEEKDAY_CLOCK)).getMessage());
        assertEquals("feePolicy must not be null",
                assertThrows(NullPointerException.class, () -> new Wallet("w-1", USD, null, WEEKDAY_CLOCK)).getMessage());
        assertEquals("clock must not be null",
                assertThrows(NullPointerException.class, () -> new Wallet("w-1", USD, policy, null)).getMessage());
    }

    @Test
    void depositAndWithdrawRejectNullAndZeroAmounts() {
        Wallet wallet = newWeekdayWallet("w-1");
        wallet.deposit(Money.of("10.00", "USD"));

        assertEquals("amount must not be null",
                assertThrows(NullPointerException.class, () -> wallet.deposit(null)).getMessage());
        assertEquals("amount must be > 0",
                assertThrows(IllegalArgumentException.class, () -> wallet.deposit(Money.zero(USD))).getMessage());

        assertEquals("amount must not be null",
                assertThrows(NullPointerException.class, () -> wallet.withdraw(null)).getMessage());
        assertEquals("amount must be > 0",
                assertThrows(IllegalArgumentException.class, () -> wallet.withdraw(Money.zero(USD))).getMessage());
    }

    // --- Invariant & Defensive Guards (DESIGN.md #10 - #12) ---

    @Test
    void depositAndWithdrawRejectMismatchedCurrency() {
        Wallet wallet = newWeekdayWallet("w-1");
        wallet.deposit(Money.of("10.00", "USD"));

        assertEquals("currency mismatch: USD vs INR",
                assertThrows(IllegalArgumentException.class, () -> wallet.deposit(Money.of("5.00", "INR"))).getMessage());
        assertEquals("currency mismatch: USD vs INR",
                assertThrows(IllegalArgumentException.class, () -> wallet.withdraw(Money.of("5.00", "INR"))).getMessage());
        assertEquals(Money.of("10.00", "USD"), wallet.getBalance());
        assertEquals(1, wallet.getTransactions().size());
    }

    @Test
    void overdraftThrowsIllegalStateExceptionAndLeavesBalanceAndLedgerUnchanged() {
        Wallet weekdayWallet = newWeekdayWallet("w-weekday");
        weekdayWallet.deposit(Money.of("10.00", "USD"));

        var weekdayEx = assertThrows(IllegalStateException.class,
                () -> weekdayWallet.withdraw(Money.of("10.01", "USD")));
        assertEquals("cannot subtract 10.01 from 10.00", weekdayEx.getMessage());
        assertEquals(Money.of("10.00", "USD"), weekdayWallet.getBalance());
        assertEquals(1, weekdayWallet.getTransactions().size());

        // Weekend fee pushes total (10.25 + 0.21 = 10.46) over 10.45 balance by 0.01
        Wallet weekendWallet = newWeekendWallet("w-weekend");
        weekendWallet.deposit(Money.of("10.45", "USD"));

        var weekendEx = assertThrows(IllegalStateException.class,
                () -> weekendWallet.withdraw(Money.of("10.25", "USD")));
        assertEquals("cannot subtract 10.46 from 10.45", weekendEx.getMessage());
        assertEquals(Money.of("10.45", "USD"), weekendWallet.getBalance());
        assertEquals(1, weekendWallet.getTransactions().size());
    }

    @Test
    void getTransactionsReturnsUnmodifiableList() {
        Wallet wallet = newWeekdayWallet("w-1");
        wallet.deposit(Money.of("10.00", "USD"));

        List<Transaction> txs = wallet.getTransactions();
        assertThrows(UnsupportedOperationException.class, () -> txs.add(txs.get(0)));
        assertThrows(UnsupportedOperationException.class, txs::clear);
    }
}
