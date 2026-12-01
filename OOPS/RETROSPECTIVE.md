# Phase 1 Retrospective: OOP Foundations in Java

> **Timeline:** Nov 23 – Dec 1, 2026  
> **Goal:** Rebuild practical, hands-on mastery of Object-Oriented Programming in Java through three progressively harder Low-Level Design (LLD) assignments — reviewed like production PRs by a senior engineer — before moving on to **SOLID Principles** and **Design Patterns**.

---

## 1. Context: What This Exercise Was About

- **Starting point:** Junior SWE with prior DSA experience and college-level OOP theory, aiming to bridge the gap between *"knowing OOP definitions"* and *"designing clean, extensible multi-class Java systems."*
- **Format:**
  1. Quick refresher on the 4 OOP pillars (Encapsulation, Abstraction, Inheritance, Polymorphism) + composition, aggregation, `enum`, `static`, and `final`.
  2. Three standalone plain-Java assignments (`assignment1`, `assignment2`, `assignment3`) with increasing design complexity.
  3. **Target bar set upfront:** `7/10` on Assignment 1, `7/10` on Assignment 2, and `8/10` on Assignment 3 (graduation bar), with one refactor/resubmission allowed per assignment.
  4. **Rule of engagement:** No framework crutches, and no blind copy-pasting of "10/10" suggestions just to inflate scores — only write changes whose *why* is understood.

---

## 2. Score Progression & Timeline

| Assignment | Problem | Focus Areas | First Pass | After Refactor | Target |
|---|---|---|---:|---:|---:|
| [`assignment1/`](assignment1/) | Library Management System (Easy) | Encapsulation, basic composition, collections | `6.0 / 10` | `8.0 / 10` | `7.0` |
| [`assignment2/`](assignment2/) | Vehicle Rental System (Medium) | Abstract classes, inheritance, polymorphism, interfaces, enums | `7.5 / 10` | `8.5 / 10` | `7.0` |
| [`assignment3/`](assignment3/) | Online Food Ordering System (Hard) | Multi-class composition, Strategy pattern, state machine | `5.5 / 10` | `8.0 / 10` | `8.0` |

> **Key signal in the numbers:** Look at the first-pass trend (**`6.0 → 7.5 → 5.5`**) vs. the refactored trend (**`8.0 → 8.5 → 8.0`**). Refactoring absorption was consistently strong once feedback landed, while first-pass design dipped when Assignment 3 required inventing collaboration boundaries and applying polymorphism to behavior (Strategy) without scaffolding.

---

## 3. Assignment-by-Assignment Breakdown & Back-and-Forth

### Assignment 1 — Library Management System ([`assignment1/`](assignment1/))
- **What was built:** `Book`, `Member`, `Library`, `Main`.
- **First-pass issues (`6.0 / 10`):**
  - Used `==` instead of `.equals()` for `String` comparisons in 5 places (masked only by Java string literal interning).
  - `Book.isAvailable` was never checked or toggled on borrow/return.
  - `Library` was bypassed: `Main` called `member.borrowBook(...)` directly and never called `library.addBook(...)`; `findBookByTitle` was missing.
  - Leaked internal `ArrayList` references directly from getters; used C#-style `PascalCase` fields/methods and wrapper types (`Boolean`, `Long`) instead of primitives.
- **The back-and-forth & refactor (`8.0 / 10`):**
  - Fixed all `.equals()` checks, availability toggling, camelCase naming, `static final int MAX_BORROW_LIMIT`, `List<>` return types with defensive copies, and made `Library.borrowBook(Member, Book)` the mediator.
  - **Self-reflection captured in code:** Noted that building a mental model of *class ownership* ("a member shouldn't grab books without going through the library") didn't come naturally at first.
  - **Conscious decision:** Deliberately stopped at `8/10` instead of copying `Map`-based lookups or custom `equals`/`hashCode` suggestions that hadn't been internalized yet.
  - **Started [`learnings.md`](learnings.md)** to capture generalizable takeaways.

### Assignment 2 — Vehicle Rental System ([`assignment2/`](assignment2/))
- **What was built:** `Rentable` (interface), `RentalStatus` (enum), `Vehicle` (abstract), `Car`, `Bike`, `Truck`, `RentalService`, `Main`.
- **What improved immediately on first pass (`7.5 / 10`):**
  - Upgraded from `ArrayList` linear scans to `Map<Integer, Vehicle>` for O(1) fleet lookups.
  - Clean abstract class + polymorphic `calculateRentalCost(int days)`, clean `RentalStatus` enum with `==` comparisons, `static final` constants, and comprehensive edge cases in `Main`.
- **First-pass gaps:**
  - Subclasses bypassed `super(...)` and called setters inside constructors; `Vehicle(int, ...)` forgot to initialize `status`, working only by accident via implicit no-arg `super()`.
  - Over-exposed setters (`setVehicleId`, `setBrand`, `setModel`, public `setStatus`), weakening encapsulation.
  - `getVehicleInfo()` returned `this` (printing raw `Object.toString()` hashes), and `rentVehicle` validated `days` without storing rental context anywhere.
- **The back-and-forth & refactor (`8.5 / 10`):**
  - Added proper `super(...)` calls, initialized `status = AVAILABLE` in the parameterized constructor, removed identity setters, made `setStatus` private, chained `toString()` overrides cleanly across parent/subclasses, and stored `customerName` + `rentalDays` on `Vehicle`.
  - **Design discussion:** Pushed back reasonably that the original `Rentable.rent(String customerName)` spec didn't ask for `days`, while still fixing the gap so rental duration wasn't lost — a healthy first taste of weighing spec compliance vs. system coherence.
  - **Curiosity question explored:** Learned the 3 levels of protecting returned collections (unmodifiable list wrapper → read-only DTO/`record` → deep copy).

### Assignment 3 — Online Food Ordering System ([`assignment3/`](assignment3/))
- **What was built:** `MenuItem`, `MenuItemCategory`, `Restaurant`, `Customer`, `CartItem`, `Cart`, `DiscountStrategy` (`FlatDiscount`, `PercentageDiscount`, `NoDiscount`), `OrderStatus`, `Order`, `OrderManager`, `Main`.
- **The struggle on first pass (`5.5 / 10`):**
  - Found the step up in class interactions noticeably harder; took multiple sittings and several design pivots, and doubted whether this could be done in a 40–60 minute interview.
  - **Biggest design miss:** Defined the `DiscountStrategy` interface, then bypassed it completely with a `DiscountType` enum + `switch` statement hardcoded inside `Cart.java`.
  - **Critical bugs:**
    1. Integer division (`PERCENTAGE / 100` → `20 / 100 == 0`) caused `PercentageDiscount` to apply `0%` off (`830` stayed `830` in output) — went unnoticed until review.
    2. `NullPointerException` in `Cart.removeItem()` and `Cart.updateQuantity()` from dereferencing `ci` before checking `ci == null` (plus checking restaurant menu presence for cart removals).
  - **Lifecycle issues:** `OrderStatus.DEFAULT` placeholder existed because `Order` was created before being placed, `Order.getOrderSummary()` omitted line items, and status transitions only blocked terminal states (allowing invalid jumps/rollbacks).
- **The back-and-forth & refactor (`8.0 / 10`):**
  - Used AI assistance transparently to plan the *order* of edits while writing every code change by hand to understand the *why*.
  - Implemented `FlatDiscount`, `PercentageDiscount`, and `NoDiscount` as true polymorphic `DiscountStrategy` classes; removed `DiscountType` and the `switch`.
  - Fixed percentage math (`double` + `100.0`), fixed null-check ordering, unified order creation/placement in `OrderManager.createOrder(...)`, removed `DEFAULT`, built an itemized `StringBuilder` receipt, and added a `VALID_TRANSITIONS` map directly inside `OrderStatus`.
  - **Also pushed back on `learnings.md`:** Asked for takeaways to be generalized as reusable principles rather than Assignment 3 trivia.

---

## 4. Honest Senior Review & Constructive Criticism

### What Went Really Well
1. **Coachability & Integrity:** Feedback wasn't ignored — each assignment visibly carried forward lessons from the prior review (naming, `HashMap` lookups, `Collections.unmodifiableList`, `==` on enums, `@Override`). Never faked progress.
2. **Testing Edge Cases:** Consistently wrote `Main.java` scenarios for limits, duplicates, missing IDs, negative quantities, and invalid transitions instead of only testing happy paths.
3. **Strong Finish on Core Patterns:** Implementing `DiscountStrategy` cleanly and encapsulating `VALID_TRANSITIONS` inside `OrderStatus` put Assignment 3 v2 squarely at the `8/10` graduation bar.

### 5 Systemic Blind Spots Still Present in the Codebase
Even in the final refactored files, five recurring patterns surfaced across assignments:

1. **Half-initialized objects & unwired fields kept sneaking back**
   - Public/package-private no-arg constructors remained in [`Book.java`](assignment1/Book.java), [`Member.java`](assignment1/Member.java) (NPE if used), [`Vehicle.java`](assignment2/Vehicle.java), and [`Order.java`](assignment3/Order.java) (NPE on `getOrderSummary()`).
   - [`MenuItem.java`](assignment3/MenuItem.java) declares `private boolean isVegetarian;` without wiring it to the constructor or a getter (dead state).
   - [`Vehicle.returnVehicle()`](assignment2/Vehicle.java) resets `status` without clearing `customerName` or `rentalDays`.
   - *Takeaway:* Trace every field's full lifecycle (*created → read → mutated → reset*) and forbid constructors that leave invalid state.

2. **`String` return values everywhere instead of programmatic contracts**
   - Almost all domain methods (`borrowBook`, `rentVehicle`, `addItem`, `updateStatus`, `cancelOrder`) return human-readable English strings instead of `boolean`, domain objects, or exceptions (`IllegalArgumentException`, `IllegalStateException`).
   - [`OrderManager.createOrder()`](assignment3/OrderManager.java) also prints directly to `System.out`.
   - *Takeaway:* Domain classes should expose machine-usable contracts and keep I/O (`System.out`) in the presentation/`Main` layer.

3. **Thin defensive validation & shared mutable references**
   - Missing guards on `null` inputs (`cart.addItem(null, 2)`), negative/out-of-range discount values (`FlatDiscount(-50)`, `PercentageDiscount(150)`), empty-cart orders, and `addItem` overwriting quantities instead of accumulating.
   - [`OrderManager.createOrder()`](assignment3/OrderManager.java) passes `cart.getCartList()` directly into `Order` — `unmodifiableList` freezes the list wrapper, not the mutable `CartItem`s inside it.
   - [`Library.borrowBook()`](assignment1/Library.java) still matches books by title and members by name instead of `isbn` / `memberId`.

4. **Lessons occasionally dropped when complexity spiked**
   - `toString()` chaining was nailed in Assignment 2, then completely omitted across Assignment 3 (`Main` reverted to manual print loops).
   - `final` on immutable fields was applied in the new `DiscountStrategy` classes, but forgotten on `MenuItem`, `Customer`, `Restaurant`, and `Order`.

5. **Output & coverage verification gaps**
   - `assignment1/Main.java` never exercises `returnBook()`.
   - `assignment3/Main.java` never exercises `NoDiscount`, `clearCart()`, `getOrdersByStatus()`, or invalid forward/backward status transitions (`PLACED → DELIVERED`).
   - The `20 / 100 == 0` bug in A3 v1 proved that *"compiles and prints"* ≠ *"verified correct output."*

---

## 5. On the 45-Minute Interview Reality Check

At Assignment 3, it felt impossible to design and implement a system of that size in 40–60 minutes. **That is normal at this stage.** Mental bandwidth was still split across Java mechanics (`Iterator`, `Map`, `unmodifiableList`, `StringBuilder`), basic OOP boundaries, and requirement parsing.

LLD interviews rarely ask for a full runnable `Main.java` or boilerplate getters — they test how fast you identify **entities, interfaces, state rules, and extension points**. Once patterns like *Strategy* and *immutable value objects* become muscle memory, speed follows naturally.

---

## 6. Readiness Verdict & Rules Going Into Phase 2 (SOLID & Design Patterns)

**Verdict: Ready to advance to SOLID Principles & Design Patterns.**  
In fact, SOLID directly addresses the exact reason Assignment 3 dipped to `5.5 / 10` on the first pass:
- **SRP (Single Responsibility):** Stops mixing discount logic into `Cart` or `System.out` into `OrderManager`.
- **OCP (Open/Closed):** Makes `enum + switch` for varying behaviors feel wrong before it gets written.
- **LSP / ISP / DIP:** Sharpens interface contracts so classes collaborate cleanly without leaking internals.

### Non-Negotiable 5-Point Checklist for All Future LLD Exercises
1. **Default every field to `private final`** — only remove `final` or add a setter if mutation after construction is genuinely required.
2. **Ban invalid object construction** — no empty no-arg constructors, no `DEFAULT` placeholder enum states.
3. **Return domain types or throw exceptions** — stop returning `String` status messages from business logic.
4. **If an `enum` + `switch` drives varying behavior, replace it with an interface + implementations** (Strategy).
5. **Verify every requirement and math output by hand** against console output before declaring done.

---

*See [`learnings.md`](learnings.md) for the distilled technical notes carried forward from this phase.*
