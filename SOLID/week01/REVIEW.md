# Week 1 Review & Rubric Evaluation

> **Project:** `SOLID/week01` — *Immutable Money & Wallet Ledger*  
> **Reviewed Against:** [ROADMAP.md](../../ROADMAP.md) (10-Point Rubric & Engineering Defaults) + [DESIGN.md](DESIGN.md)  
> **Test Run Verification:** `mvn test -pl SOLID/week01` → **33 tests run, 0 failures, 0 errors** (`MoneyTest`: 16, `FeePolicyTest`: 4, `WalletTest`: 12, `SetupSmokeTest`: 1).

---

## 1. Score Summary (Pre-Change-Request)

| Area | Score | Max | Notes |
|---|---:|---:|---|
| **Scoping, Assumptions & Invariants** | **2.0** | 2.0 | Clear scope, 6 explicit invariants, Mermaid class + sequence diagrams, and test plan locked in `DESIGN.md` before coding. |
| **Domain Model & Ownership** | **2.6** | 3.0 | Clean Value Object (`Money`) vs. Entity (`Wallet` with ID-only `equals`/`hashCode`), `FeePolicy` with injected `Clock`, and one-way dependencies. Minor deductions: missing `final` on immutable fields in `Wallet` and `FeePolicy`; redundant `requireSameCurrency(this)` in `Money.isZero()`. |
| **Contracts, Validation & Failure Handling** | **1.6** | 2.0 | Strong preconditions in `Money`, `FeePolicy`, `Wallet`, atomic overdraft rejection, `List.copyOf` history snapshot, and `Optional` lookup. Deduction: `Transaction` record has no compact constructor validation (allows `null` fields or blank ID). |
| **Automated Tests (JUnit 5)** | **1.6** | 2.0 | 32 solid tests covering scale normalization, `HALF_UP` rounding, `Clock.fixed` weekday/weekend fees, atomic overdraft failure, and `UnsupportedOperationException` on history mutation. Minor deduction: AI-authored test suite (missed `Transaction` validation gap; couples assertions tightly to exact exception message strings) and leftover `SetupSmokeTest`. |
| **Tradeoffs & Extensibility** | **0.4** | 1.0 | Good pragmatic choice keeping `FeePolicy` as a concrete class (YAGNI). Remaining `0.6` is gated on completing the **Change-Request Test** below in Session 4. |
| **Total** | **8.2** | **10.0** | **Passes Exit Threshold (`>= 7.5 / 10`, Tests `>= 1.5`, Domain Model `>= 2.0`)** — finalize Session 4 cleanup + Change-Request Test before Week 2. |

---

## 2. Detailed Code Review Findings

### What Worked Well
- **Value Object encapsulation (`Money.java`):** All ugly `BigDecimal` scale/rounding logic is quarantined inside `Money`. `Wallet` and `FeePolicy` stay readable because they speak in `add()`, `subtract()`, `percentage()`, and `isGreaterThan()`.
- **Atomic failure (`Wallet.withdraw`):** Computing `fees` and `balance.subtract(amount.add(fees))` *before* updating `balance` or appending to `transactions` guarantees overdrafts never corrupt state.
- **Entity identity (`Wallet.equals` / `hashCode`):** Compares solely on `walletId`, ignoring mutable `balance` and `transactions`.
- **Immutability & absence (`Wallet.getTransactions`, `findTransactionById`):** Uses `List.copyOf(this.transactions)` and `Optional<Transaction>` cleanly, with zero `System.out.println` in domain classes.

### Gaps to Fix in Session 4 Refactor
1. **`Transaction.java` — Missing Constructor Validation (High):**  
   `Transaction` is a `public record` with an empty body (`lines 5–14`), allowing `new Transaction(null, null, null, null, null, null)` or a blank `transactionId`. Add a compact constructor validating non-null fields (`Objects.requireNonNull`) and non-blank `transactionId`.
2. **`Wallet.java` & `FeePolicy.java` — Missing `final` on Non-Mutable Fields (Medium):**  
   In `Wallet` (`walletId`, `currency`, `transactions`, `feePolicy`, `clock`) and `FeePolicy` (`clock`), mark every field that does not change after construction as `private final` (leaving only `Wallet.balance` mutable).
3. **`Money.java` — Redundant Self-Check in `isZero()` (Low):**  
   Line 62 calls `requireSameCurrency(this);`, which compares `this.currency` to itself. Remove that line.
4. **Test Cleanup (Low):**  
   Delete `SetupSmokeTest.java` and add a test proving invalid `Transaction` construction is rejected. Also avoid asserting exact exception wording (`"cannot subtract ..."`) everywhere unless message text is an explicit API contract—asserting exception type + invariant state is less brittle.

---

## 3. Session 4: Change-Request Test (Pending)

To complete the **Tradeoffs & Extensibility** evaluation (`ROADMAP.md`), apply this new requirement and record which classes changed and why:

> **Change Request:**  
> Add an optional **daily withdrawal limit** to `Wallet` (e.g., a maximum total withdrawal principal per calendar day in the `Clock`'s timezone, counting successful withdrawals on that date—excluding fees). Exceeding the daily limit must throw `IllegalStateException` and leave `balance` and `transactions` unchanged.

### Session 4 Checklist
- [ ] Fix the 4 code review items above (`Transaction` validation, `final` fields, `Money.isZero()`, remove `SetupSmokeTest`).
- [ ] Implement the **Change Request** and write at least **3 JUnit tests for it yourself** (within daily limit across multiple withdrawals, rejecting over-limit without mutating balance/history, resetting on the next calendar day via `Clock`).
- [ ] Record in this file (or `learnings.md`) which classes changed and why.
- [ ] Add Week 1 generalizable takeaways to `learnings.md` (and trace 1 production flow at work).


---

## 4. Re-Review After Cleanup Fixes (Pass 2)

> **Test Run Verification:** `mvn test -pl SOLID/week01` → **34 tests run, 0 failures, 0 errors** (`TransactionTest`: 2, `MoneyTest`: 16, `FeePolicyTest`: 4, `WalletTest`: 12).

### Updated Rubric Score (Still Pending Change-Request Test)

| Area | Score | Max | Delta & Notes |
|---|---:|---:|---|
| **Scoping, Assumptions & Invariants** | **2.0** | 2.0 | `—` Unchanged. |
| **Domain Model & Ownership** | **3.0** | 3.0 | `+0.4` All immutable fields in `Wallet` and `FeePolicy` are now `private final`; redundant `requireSameCurrency(this)` removed from `Money.isZero()`. |
| **Contracts, Validation & Failure Handling** | **2.0** | 2.0 | `+0.4` `Transaction` compact constructor now validates all fields non-null and `transactionId` non-blank. Zero half-initialized objects remain. |
| **Automated Tests (JUnit 5)** | **1.8** | 2.0 | `+0.2` `SetupSmokeTest` deleted, `TransactionTest` added (2 tests), and `WalletTest` assertions decoupled from exact exception wording. Remaining `0.2` reserved for self-written Change-Request tests. |
| **Tradeoffs & Extensibility** | **0.4** | 1.0 | `—` Change-Request Test (daily withdrawal limit) not yet implemented. |
| **Total** | **9.2** | **10.0** | **Strong Pass (`>= 7.5 / 10`)** — complete the Change-Request Test in Section 3 to unlock the final `0.8` points. |

### Verification of Requested Fixes
- `Transaction.java`: Compact constructor added (`Objects.requireNonNull` on all 6 fields + `isBlank()` guard).
- `Wallet.java` & `FeePolicy.java`: All non-mutable fields marked `private final`.
- `Money.java`: `isZero()` cleaned up.
- `TransactionTest.java`: Added; `SetupSmokeTest.java`: Removed; `WalletTest.java`: Decoupled from exact exception message strings.
