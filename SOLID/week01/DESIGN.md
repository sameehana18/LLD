# Week 1 Design Blueprint: Immutable Money & Wallet Ledger

> **Session 2 Output** — Locked before writing Java implementation in Session 3.

---

## 1. Scope & Assumptions

- Single-currency wallet starting at `0.00` balance (minimum balance = `0.00`; no overdrafts).
- `Money` allows `0.00` (`>= 0`) so zero-value fees and zero starting balances are valid values, while `Wallet.deposit` and `Wallet.withdraw` require strictly positive (`> 0`) amounts.
- Weekday fee (Mon–Fri): `0.00`.
- Weekend fee (Sat–Sun): `2%` of withdrawal amount, rounded with `RoundingMode.HALF_UP`.
- Each successful deposit or withdrawal appends **1** immutable `Transaction` record to the wallet's ledger.
- No persistence, UI, or `Main.java` — behavior is verified exclusively via JUnit 5 tests.

---

## 2. Hard Invariants (Rules That Must Never Break)

1. **Valid `Money`:** `amount != null`, `currency != null`, `amount >= 0`, and scale is normalized to `currency.getDefaultFractionDigits()`.
2. **Currency Integrity:** Arithmetic on two `Money` values (`add`, `subtract`) and all `Wallet` operations (`deposit`, `withdraw`) must reject mismatched currencies.
3. **Positive Operations:** `Wallet.deposit(amount)` and `Wallet.withdraw(amount)` reject amounts `<= 0`.
4. **No Overdraft (Atomic Failure):** If `amount + fee > balance`, withdrawal fails with `IllegalStateException`, and **neither `balance` nor `transactions` changes**.
5. **Immutable Ledger History:** `Wallet.getTransactions()` returns an unmodifiable snapshot (`List.copyOf(...)`) of immutable `Transaction` records; callers cannot mutate wallet history.
6. **No Half-Initialized Objects:** All required constructor arguments (`walletId`, `currency`, `feePolicy`, `clock`) are validated non-null/non-blank upfront.

---

## 3. Domain Model & Ownership

| Type | Kind | Owns / Enforces |
|---|---|---|
| `Money` | Value Object (`record`) | Non-null/non-negative amount, normalized scale, currency-match checks on `add` / `subtract` / comparisons |
| `TransactionType` | `enum` (`DEPOSIT`, `WITHDRAWAL`) | Closed set of ledger entry types |
| `Transaction` | Immutable Ledger Record (`record`) | `transactionId`, `type`, `amount`, `fee`, `balanceAfter`, `timestamp` (`Instant` from `Clock`) |
| `FeePolicy` | Policy Class | Injected `Clock`; calculates `0.00` on Mon–Fri and `2%` (`HALF_UP`) on Sat–Sun |
| `Wallet` | Entity (`equals`/`hashCode` by `walletId`) | `walletId`, `currency`, `balance`, `transactions`, `feePolicy`, `clock`; enforces positive operations, currency match, no-overdraft rule, immutable history copy, and `Optional` lookup |

### Class & Dependency Diagram

```mermaid
classDiagram
    direction TB

    class Wallet {
        -String walletId
        -Currency currency
        -Money balance
        -List~Transaction~ transactions
        -FeePolicy feePolicy
        -Clock clock
        +deposit(Money amount) Money
        +withdraw(Money amount) Money
        +getBalance() Money
        +getTransactions() List~Transaction~
        +findTransactionById(String transactionId) Optional~Transaction~
    }

    class FeePolicy {
        -Clock clock
        +calculateFee(Money withdrawalAmount) Money
    }

    class Money {
        <<record>>
        +BigDecimal amount
        +Currency currency
        +of(String amount, String currencyCode)$ Money
        +zero(Currency currency)$ Money
        +add(Money other) Money
        +subtract(Money other) Money
        +percentage(BigDecimal percent) Money
        +isGreaterThan(Money other) boolean
        +isZero() boolean
    }

    class Transaction {
        <<record>>
        +String transactionId
        +TransactionType type
        +Money amount
        +Money fee
        +Money balanceAfter
        +Instant timestamp
    }

    class TransactionType {
        <<enumeration>>
        DEPOSIT
        WITHDRAWAL
    }

    class Clock {
        <<java.time.Clock>>
    }

    Wallet --> FeePolicy : asks for fee
    Wallet --> Clock : timestamps entries
    Wallet *-- "0..*" Transaction : owns ledger
    Wallet --> Money : tracks balance
    FeePolicy --> Clock : checks day of week
    FeePolicy ..> Money : computes fee
    Transaction --> TransactionType : has type
    Transaction --> Money : records amounts
```

### Critical Flow: `withdraw(amount)` Sequence

```mermaid
sequenceDiagram
    actor Caller
    participant W as Wallet
    participant FP as FeePolicy
    participant C as Clock

    Caller->>W: withdraw(amount)
    W->>W: validate currency match & amount > 0
    W->>FP: calculateFee(amount)
    FP->>C: LocalDate.now(clock)
    C-->>FP: day of week
    FP-->>W: fee (0.00 weekday / 2% weekend)
    W->>W: totalDebit = amount.add(fee)

    alt totalDebit > balance
        W-->>Caller: throw IllegalStateException (balance & ledger unchanged)
    else totalDebit <= balance
        W->>W: balance = balance.subtract(totalDebit)
        W->>C: clock.instant()
        C-->>W: timestamp
        W->>W: append immutable Transaction
        W-->>Caller: return new balance
    end
```

---

## 4. Public Contracts (Method Signatures & Failure Modes)

- **`Money` (record: `BigDecimal amount, Currency currency`)**
  - Convenience factory: `Money.of(String amount, String currencyCode)` / `Money.zero(Currency)`
  - `Money add(Money other)` — throws `IllegalArgumentException` on currency mismatch
  - `Money subtract(Money other)` — throws `IllegalArgumentException` on currency mismatch or negative result
  - `Money percentage(BigDecimal percent)` — calculates percentage rounded with `RoundingMode.HALF_UP`
  - `boolean isGreaterThan(Money other)` / `boolean isZero()` — currency-checked comparisons

- **`FeePolicy`**
  - `FeePolicy(Clock clock)` — throws `NullPointerException` if `clock == null`
  - `Money calculateFee(Money withdrawalAmount)` — throws `NullPointerException` / `IllegalArgumentException` if null or `<= 0`; returns `Money.zero(currency)` on weekdays and `2%` (`HALF_UP`) on Sat/Sun

- **`Wallet`**
  - `Wallet(String walletId, Currency currency, FeePolicy feePolicy, Clock clock)` — validates non-blank ID, non-null collaborators; starts with `Money.zero(currency)`
  - `Money deposit(Money amount)` — throws `IllegalArgumentException` on wrong currency or `<= 0`; returns new balance
  - `Money withdraw(Money amount)` — throws `IllegalArgumentException` on wrong currency or `<= 0`; throws `IllegalStateException` if `amount + fee > balance`; returns new balance
  - `Money getBalance()`
  - `List<Transaction> getTransactions()` — returns `List.copyOf(transactions)`
  - `Optional<Transaction> findTransactionById(String transactionId)` — validates non-blank ID; returns `Optional.empty()` when absent
  - `equals` / `hashCode` based solely on `walletId`

---

## 5. Test Plan (JUnit 5)

### Happy Paths
1. Deposit increases balance and appends a `DEPOSIT` transaction with `0.00` fee and timestamp from `Clock`.
2. Weekday withdrawal deducts exact `amount` (`0.00` fee) and appends a `WITHDRAWAL` transaction.
3. Weekend withdrawal deducts `amount + 2% fee` (with `HALF_UP` rounding check, e.g., `10.25` -> `0.21` fee).
4. Exact-balance boundary: withdrawing when `amount + fee == balance` succeeds and leaves `0.00`.
5. `findTransactionById` returns `Optional` containing the matching transaction when present, and `Optional.empty()` when missing.
6. `Money` scale normalization: `10.0 USD` equals `10.00 USD`; `Wallet` equality matches by `walletId` even after balance changes.

### Construction & Input Failures
7. `Money` rejects `null` amount, `null` currency, and negative amount (`-0.01`).
8. `Wallet` rejects blank/null `walletId` and `null` `currency` / `feePolicy` / `clock`.
9. `deposit` and `withdraw` reject `0.00` and negative/invalid amounts.

### Invariant & Defensive Guards
10. Currency mismatch fails in `Money` arithmetic (`add`/`subtract`) and in `Wallet.deposit` / `Wallet.withdraw`.
11. Overdraft rejection: when `amount + fee > balance` (even by `0.01`, including weekend fee pushing total over balance), `IllegalStateException` is thrown **and** balance + transaction list remain unchanged.
12. `wallet.getTransactions().add(...)` (or `.clear()`) throws `UnsupportedOperationException`.
