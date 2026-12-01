# Low-Level Design (LLD) Mastery Roadmap (Revised)

> **Learner Profile:** Full-time Junior Software Engineer using Java (strong DSA & college OOP baseline; starting from scratch on SOLID, Design Patterns, automated unit testing, and end-to-end system modeling).  
> **Time-Box:** **15 Weeks (~3.5 Months, e.g., Dec 7 – Mar 21)** at **6–8 hours/week** (includes a year-end holiday/catch-up buffer and realistic scope for a full-time work schedule).  
> **Dual Goal:**
> 1. Write noticeably cleaner, testable, defensive Java in **daily production SWE work** (features & PR reviews).
> 2. Confidently handle **45–60 minute LLD interviews** — from clarifying ambiguous plain-English prompts and defending a domain model to implementing tested Java code.

---

## 📊 Big-Picture Progression

| Phase | Weeks | Core Focus | Target Weekly Hours |
|---|---|---|---|
| **Phase 1: OOP Foundations** *(Done)* | Completed | Encapsulation, abstraction, inheritance, polymorphism, basic composition ([`OOPS/RETROSPECTIVE.md`](OOPS/RETROSPECTIVE.md)) | — |
| **Phase 2: Java Craft, Testing & SOLID** | **Weeks 1–5** *(incl. Week 4 Holiday/Buffer)* | JUnit 5, contracts, value objects, domain modeling, SOLID principles, dependency injection | 6–8 hrs/wk *(Week 3 light, Week 4 buffer)* |
| **Phase 3: Core Patterns & Concurrency** | **Weeks 6–9** | 7 core implementation patterns + 3 code-reading patterns, equality/money craft, concurrency & backend data integrity | 6–8 hrs/wk |
| **Phase 4: End-to-End LLD & Timed Mocks** | **Weeks 10–15** | 3 full systems from ambiguous plain-English prompts (Design Blueprint gated before code) + 2 timed interview mocks | 6–8 hrs/wk |

---

## 🧱 Engineering Defaults Carried Into Every Week

1. **Automated tests over `Main.java` eyeballs:** Every exercise from Week 1 onward includes JUnit 5 tests covering happy paths, invalid inputs, edge cases, and state transitions.
2. **`private final` as a default, not a dogma:** Keep identity and value fields immutable by default; allow controlled mutation only where domain state genuinely changes (e.g., `OrderStatus`, `CartItem` quantity).
3. **Ban half-initialized objects:** Validate preconditions in constructors; avoid empty no-arg constructors or `DEFAULT` placeholder enum states; write tests verifying invalid construction fails.
4. **Domain return types & exceptions over `String` messages:** Use `IllegalArgumentException` / `IllegalStateException` (or explicit domain result types) for failures; keep `System.out.println` out of domain and service classes.
5. **Pragmatism over dogma (`enum + switch` & interfaces):** Do **not** ban `enum + switch` blindly — a `switch` inside a single factory or over a closed type set is often cleaner than extra classes. Reconsider `switch` when the same type-branching spreads across multiple places or grows with every feature. Similarly, do **not** invent interfaces for speculative extensibility (YAGNI); introduce an interface when you have 2+ implementations, a real test seam (`Clock`, repository, gateway), or a clear axis of change.

---

## 📏 Consistent 10-Point Review Rubric & Exit Gate

Every major deliverable (Weeks 1, 2, 5, 6, 7, 8, 9, and all Phase 4 systems) is graded on this exact **10-point rubric**:

| Area | Max Points | What Is Checked |
|---|---:|---|
| **Scoping, Assumptions & Invariants** | **2.0** | Clear scope boundaries, explicit assumptions, hard business rules listed before coding |
| **Domain Model & Ownership** | **3.0** | Entities vs. value objects, clear state ownership (*Tell, Don't Ask*), composition over inheritance, cohesive classes |
| **Contracts, Validation & Failure Handling** | **2.0** | Defensive constructor/method checks, meaningful exceptions/return types, immutability / defensive copies (`List.copyOf`) |
| **Automated Tests (JUnit 5)** | **2.0** | Happy path + boundary cases + invalid construction/input + state transition / contention tests |
| **Tradeoffs & Extensibility** | **1.0** | Clear explanation of alternatives not taken + passes the **Change-Request Test** |

- **Exit Threshold:** **7.5 / 10** (with at least `1.5/2` on Tests and `2.0/3` on Domain Model). If you score below **7.5**, refactor the weakest area before starting the next week.
- **Change-Request Test (after major builds):** Have a reviewer (ideally a senior colleague on 2+ designs, or AI instructed to challenge rather than spoil) inject **one new requirement** after submission. Record which classes changed and why — this measures extensibility far better than counting patterns.

---

## ⏱️ Weekly Cadence (~6–8 Hours/Week)

- **Session 1 (1.5h, weekday):** Learn concepts from scratch + trace examples of bad vs. clean code.
- **Session 2 (1.5h, weekday):** Complete a **30-minute Design Drill** or **Design Blueprint** (`DESIGN.md`) + test plan before coding.
- **Session 3 (3–4h, weekend):** Implement in Java + write JUnit 5 tests + submit for review & Change-Request test.
- **Session 4 (1h, weekday):** Refactor weakest rubric area + read 1 production code flow at work + add generalizable notes to `learnings.md`.

---

## Phase 2: Java Craft, Testing, Domain Modeling & SOLID (Weeks 1–5)

### Week 1 — Java Contracts, Testing & Domain Modeling Foundations
*Why first: fixes the prerequisite gaps (testing, money math, equality, value objects) before you touch SOLID or refactoring.*
- **Learning Objectives:**
  - Set up a clean **Maven or Gradle** Java project with **JUnit 5** (keep using it for every week going forward).
  - Distinguish **Entities** (have identity + mutable lifecycle, equality by ID) vs. **Value Objects** (immutable, equality by value — Java `record`, `equals`/`hashCode`).
  - Design strong **contracts & defensive code**: constructor preconditions, `List.copyOf` / unmodifiable collections, `Optional` for absent lookups, when to throw exceptions vs. return a result type, and injecting `java.time.Clock` instead of calling `LocalDateTime.now()` directly.
  - Handle currency safely with **`BigDecimal`** (scale/rounding) or integer minor units (cents/paise).
- **Hands-on Exercise (~3–4h):** *Immutable Money & Wallet Ledger*
  - Build `Money` (Java `record` or immutable class using `BigDecimal` + currency mismatch guard), `Wallet` (enforces non-negative balance invariant, defensive transaction history copy), and `FeePolicy` using an injected `Clock` (e.g., weekend vs. weekday fee).
  - **Mandatory JUnit 5 Tests:** Invalid construction (negative amount, null currency), currency mismatch exception, balance overdraft rejection, immutability of returned transaction list, time-dependent fee using a fixed `Clock`.

### Week 2 — Single Responsibility (SRP), Open/Closed (OCP) & Domain Modeling Method
- **Learning Objectives:**
  - **Domain Modeling Method (applied every week from here on):**
    1. *Use Cases & Scope* → 2. *Hard Invariants* → 3. *Who Owns & Enforces Each Invariant* → 4. *Objects, Contracts & Sequence Flow* (guided by **Cohesion**, **Coupling**, and **Tell, Don't Ask**).
  - **SRP:** One reason to change / one actor — separating business rules, persistence, and I/O formatting without creating pointless 1-method micro-classes.
  - **OCP:** Extending behavior via polymorphism behind clean interfaces when variants genuinely evolve — and recognizing when a simple `switch` is actually fine.
  - **30-Min Design Drill:** Given a 4-line prompt (*Library Fine & Reminder System*), write a 1-page `DESIGN.md` (use cases, invariants, ownership, sequence flow) with **zero Java code**.
- **Hands-on Assignment (~3.5h):** *Invoice & Tax Refactor*
  - Start from a messy single-class `InvoiceProcessor` (mixing tax math, discount `if/else`, receipt formatting, and console printing).
  - **Step 1 (Characterization Tests):** Write JUnit tests locking down existing behavior *before* touching code.
  - **Step 2 (Refactor):** Split into cohesive domain/formatter/notifier collaborators using `BigDecimal` and constructor-passed abstractions, then add a new tax rule via OCP.

### Week 3 — Liskov Substitution (LSP) & Interface Segregation (ISP) *(Light Week)*
- **Learning Objectives:**
  - **LSP:** Why inheritance requires behavioral substitutability (preconditions, postconditions, invariants), not real-world "IS-A" phrasing (`Square extends Rectangle`, `ReadOnlyDocument` throwing `UnsupportedOperationException`). Replacing fragile inheritance with **composition**.
  - **ISP:** Splitting bloated interfaces into focused capability contracts so implementations never need dummy methods.
  - **30-Min Design Drill:** Model a *Smart Home Device Controller* (lights, thermostats, cameras, read-only sensors) focusing purely on capability interfaces vs. inheritance traps.
- **Hands-on Exercise (~2.5–3h):** *Payment Method Capabilities Refactor*
  - Refactor a fat `PaymentMethod` interface (forcing `CashPayment` / `GiftCard` to throw `UnsupportedOperationException` on `refund()` and `setupAutoPay()`) into segregated capability interfaces (`Payable`, `Refundable`, `RecurringCapable`) with JUnit contract tests verifying every implementation obeys LSP.

### Week 4 — Mid-Point Holiday & Consolidation Buffer
- **Purpose:** Protects momentum around year-end holidays or heavy work weeks.
- **If caught up:** Re-read your `OOPS/` code and Week 1–3 JUnit tests, or spend 2 hours tracing one end-to-end HTTP request in your codebase at work and critiquing one class boundary.

### Week 5 — Dependency Inversion (DIP), Test Doubles & Phase 2 Capstone
- **Learning Objectives:**
  - **DIP & Constructor Injection:** High-level policies depend on domain interfaces (`SubscriptionRepository`, `PaymentGateway`, `Clock`), not concrete DB/HTTP implementations.
  - **Testing with Doubles:** Difference between **Fakes** (e.g., working `InMemorySubscriptionRepository` backed by a `HashMap`) and **Mocks/Stubs** — prefer Fakes for state/repositories and simple Stubs/Mocks for external side effects.
- **Phase 2 Capstone (~4–5h):** *Subscription Billing Service*
  - Build a clean service managing plan upgrades, cancellations, and renewals (using `BigDecimal` Money, injected `Clock`, `InMemorySubscriptionRepository` fake, and `PaymentGateway` stub).
  - **Evaluation Focus:** Do **not** force all 5 SOLID principles artificially; pass the **Change-Request Test** (e.g., *"Add a 7-day trial period or prorated mid-cycle upgrade"*) cleanly with full JUnit coverage.

---

## Phase 3: Core Design Patterns, Java Craft & Concurrency (Weeks 6–9)

> **Philosophy:** Focus deeply on **7 high-leverage implementation patterns** instead of memorizing all 23 Gang of Four patterns. For every pattern, you must be able to answer: *"What simpler alternative exists, and why does this problem justify the pattern?"*

### Week 6 — Behavioral Patterns I: Strategy & State
- **Learning Objectives:**
  - **Strategy:** Interchangeable runtime algorithms (pricing, routing, fee policies) vs. simple Java lambdas when there's only one stateless method.
  - **State:** Encapsulating state-specific behavior and transitions into dedicated state objects — and knowing **when a simple `enum` + transition map is enough** vs. when full State classes actually earn their keep.
  - **30-Min Design Drill:** State diagram + ownership analysis for a *Document Approval Workflow* or *Ride-Sharing Trip Lifecycle*.
- **Hands-on Assignment (~4h):** *Vending Machine*
  - States: `Idle`, `HasMoney`, `Dispensing`, `OutOfStock` (or `SoldOut`); pluggable `ChangeDispenserStrategy` / pricing logic.
  - **Mandatory JUnit Tests:** Invalid coin/selection transitions in wrong states, exact change vs. insufficient funds, out-of-stock guard, refund/cancel flow.

### Week 7 — Creational Patterns: Factory Method & Builder *(+ Recognition Notes)*
- **Learning Objectives:**
  - **Factory Method / Simple Factory:** Centralizing object creation so domain callers stay decoupled from concrete subtypes.
  - **Builder:** Safely constructing complex immutable objects with optional/validated fields (validating invariants inside `build()`).
  - **Recognition-Only (15–20 mins each):**
    - **Abstract Factory:** When matching families of objects must vary together.
    - **Singleton (with skepticism):** Thread-safe initialization vs. why Spring's container-managed singleton beans are *not* GoF Singletons (and why global mutable singletons hurt tests).
- **Hands-on Assignment (~3.5h):** *Validated Report / Notification Request Builder + Channel Factory*
  - Build an immutable `ReportConfig` via Builder (enforcing cross-field invariants in `build()`) and a Notification/Exporter Factory, backed by JUnit tests for invalid combinations.

### Week 8 — Observer, Decorator & Adapter *(+ Code-Reading Patterns)*
- **Learning Objectives:**
  - **Observer (Pub/Sub):** Decoupling domain events from independent listeners (handling listener errors safely).
  - **Decorator:** Layering optional runtime behaviors (`Logging`, `Retry`, `Caching`, or order add-ons) without subclass explosion.
  - **Adapter:** Translating an awkward external/legacy SDK API into a clean interface your domain owns (one of the highest-ROI patterns in daily SWE work).
  - **Recognition-Only (for reading Java/Spring codebases):** **Facade** (clean wrapper over subsystems), **Template Method** (skeleton algorithm in base class, e.g., Spring `JdbcTemplate` / callbacks), **Proxy** (interception/AOP/lazy loading).
- **Hands-on Assignment (~4h):** *Order Event Notifier + Resilient Payment Gateway Wrapper*
  - Wrap a clunky mock external SDK via **Adapter**, layer **Retry + Logging** via **Decorator**, and emit order events to independent subscribers via **Observer** — all verified with JUnit fakes/stubs.

### Week 9 — Concurrency & Backend Data Integrity for LLD *(Dedicated Full Week)*
*Why a full week: single-threaded code breaks immediately in real multi-user systems and senior-leaning LLD rounds (Parking Lot gates, BookMyShow seats).*
- **Learning Objectives:**
  - **Core Java Concurrency Hazards:** Race conditions (`check-then-act` bugs), visibility (`volatile`), deadlock ordering, and why **immutability** eliminates entire classes of bugs.
  - **Practical Primitives:** Atomic `Map` operations (`compute`, `computeIfAbsent`, `putIfAbsent`), `AtomicInteger`/`AtomicLong`, lock granularity (`synchronized` / `ReentrantLock` per resource vs. coarse global locks).
  - **Writing Contention Tests:** Using `ExecutorService` + `CountDownLatch` in JUnit to prove two threads cannot double-book the last item.
  - **Real-Backend Reality Check:** Understand why in-memory Java locks (`synchronized`) **do not** protect across multiple app servers in production — connect this to **database unique constraints, ACID transactions, optimistic locking (`version` column), and idempotency keys**.
- **Hands-on Exercise (~4h):** *Thread-Safe Inventory / Slot Reservation Component*
  - Build a small reservation service that prevents double-booking under concurrent threads, verified by multi-threaded JUnit contention tests (`N` threads competing for `1` remaining slot → exactly `1` succeeds).

---

## Phase 4: End-to-End LLD Mastery & Timed Mocks (Weeks 10–15)

> **What changes in Phase 4:** **Zero scaffolding.** Prompts are 3–5 sentences of ambiguous plain English — just like an interview or a vague product ticket.

### Mandatory Two-Stage Workflow for Every System

#### Stage 1: Design Blueprint (`DESIGN.md` — No Java Code Yet)
Must include:
1. **Clarifying Questions, Scope & Assumptions** (what's in, what's out, concurrency/scale assumptions).
2. **Core Use Cases & Hard Invariants** (rules that must never break).
3. **Domain Model & Ownership** (entities vs. value objects, mutability, who enforces each invariant).
4. **Public Contracts, Diagrams & Lifecycle** (interfaces, method signatures with exceptions/return types, ASCII/Mermaid **class diagram** + **1–2 sequence diagrams** for critical flows + state transitions).
5. **Test Plan** (list of happy, boundary, failure, and concurrency tests to write).

> **Gate:** Review and stress-test `DESIGN.md` *before* writing any Java code.

#### Stage 2: Implementation, JUnit Verification & Change-Request Review
Implement in Java, run the full JUnit suite, pass the **10-point rubric (`7.5+/10`)** + a **Change-Request Test**, and complete one refactor pass.

---

### Week-by-Week Phase 4 Schedule

- **Weeks 10–11 — System 1: Parking Lot System** *(2 weeks)*
  - **Scope:** Multi-floor lot, spot types (`Compact`, `Large`, `EV`), entry/exit gates, allocation strategies (nearest vs. best fit), fee strategies using injected `Clock`, thread-safe spot allocation across concurrent gates.
  - **Deliverable:** Approved `DESIGN.md` (with class + entry/exit sequence diagrams) → Java + JUnit (including concurrent gate test) → Change-Request test (e.g., *"Add EV charging fee or reserved VIP spots"*).

- **Week 12 — System 2: Splitwise (Expense Sharing Core)** *(1 week — focused scope)*
  - **Scope:** Users, groups, `BigDecimal`/minor-unit `Money`, `Equal` / `Exact` / `Percentage` split strategies, strict invariant checks (splits must sum cleanly, handle rounding remainder deterministically), user balance sheet queries.
  - **Scope guard:** *Debt simplification (min-cashflow graph) is strictly optional* — only do it if core + tests finish early.

- **Weeks 13–14 — System 3: BookMyShow (Ticket Booking System)** *(2 weeks)*
  - **Scope:** Theatres, screens, shows, seats, seat locking with expiration/TTL (using injected `Clock`), state transitions (`AVAILABLE → LOCKED → BOOKED`), concurrent booking contention tests, payment failure rollback, and a design note explaining how seat locking maps to DB transactions / optimistic locking in distributed production systems.

- **Week 15 — Timed Interview Mocks & Debrief** *(2 mocks inside the 6–8h budget)*
  - **Mock 1 (60 mins — 20m `DESIGN.md` + 40m core Java/tests):** **Tic-Tac-Toe** or **Snake & Ladder** (decoupled game loop, extensible rules, Human/Bot strategy).
  - **Debrief (1h):** Inspect where time leaked (over-coding boilerplate vs. unclear boundaries).
  - **Mock 2 (60 mins):** **Rate Limiter** (Token Bucket / Sliding Window strategies, thread safety, `Clock` injection, boundary tests).
  - **Final Calibration:** Compare Mock 1 vs. Mock 2 speed, clarity of verbal/written tradeoffs, and rubric scores.

---

## 💼 Daily Full-Time SWE Application (Weekly Habit)

Apply principles **only when they solve a real pain point** — never force a Design Pattern into a work PR just to practice it:
1. **Once a week (30 mins):** Pick one endpoint or service flow in your team's codebase, trace it end-to-end, and write down: *"Where are invariants enforced? Which Spring/Java patterns are already used here (Adapters, Builders, Proxies, Strategies)? What is one thing that feels tightly coupled?"*
2. **In PR Reviews:** Look gently for missing input validation, leaked mutable lists, `check-then-act` race conditions, and growing `if/else` chains that duplicate branching logic.
3. **Before Coding Tickets:** Spend 10 minutes jotting down **Use cases → Invariants → Ownership → Failure cases** before creating new classes.

---

## 🎯 Final Mastery Checklist (End of Week 15)

You've graduated from this roadmap when:
1. Given an ambiguous 4-line prompt, you produce a crisp **Design Blueprint + test plan in 15–20 minutes** without guesswork.
2. Every system you write starts with **JUnit 5 tests, explicit invariants, safe currency/equality handling, and clean failure contracts**.
3. You comfortably implement core patterns (**Strategy, State, Builder, Factory, Observer, Decorator, Adapter**) and **explicitly skip them** when simpler code is cleaner.
4. You can reason clearly about **both single-JVM concurrency** (`ConcurrentHashMap`, locks, `Clock`-based TTL) and **multi-server production reality** (DB constraints, optimistic locking, idempotency).
