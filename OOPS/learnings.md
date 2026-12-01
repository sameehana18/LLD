# Learnings from OOPS assignment (LLD Roadmap)

- In java, always use .equals() instead of == 
- Use camelCase in java code as it is the industry standard
- use primitive types as much as possible (boolean VS Boolean)
- use final for values that shouldn't change, static for values shared across all instances, and private to restrict access.
- use generic interfaces like List<> so that they are extendable
- if there is a private array then always return a copy of it in the getter or better return an immutable copy



- Map and other DS do not take primitive datatypes (int vs Integer)
- always use @Override for abstract method implementations in a subclass
- if getters and setters are present in the parent class, child classes can use them.
- for enums and comparing an object for null its better to use == so that code wont crash when its null.
- using == is better for enums
- take a step back, try to understand what are the existing components (entities) and 
try to see how they can interconnect and do something before implementing something new that does the same thing.
- Not every field needs a setter. Ask: "should this change after construction?" If no → final, no setter.
- Always call super(...) from subclass constructors — the parent owns its fields.
- Override toString() when you want objects to be printable.

### Assignment 3 (Online Food Ordering System)
- **Strategy Pattern over switch/enum:** When behavior varies (like discount calculations), define an interface and pass concrete implementations instead of hardcoding a `switch` on an enum. Adding a new variant should mean adding a new class, not editing existing logic.
- **Beware integer division:** In Java, `int / int` truncates (`20 / 100 == 0`). Use `double` (`100.0`) or `BigDecimal` for percentages and money calculations.
- **Null-check before dereferencing:** Always check `if (obj == null)` *before* calling any method on `obj`, or you will hit a `NullPointerException`.
- **Enforce full state transitions, not just terminal states:** Use a transition map (e.g., `Map<OrderStatus, Set<OrderStatus>>`) inside the status enum so orders cannot skip steps or move backwards.
- **Unmodifiable list ≠ immutable elements:** `Collections.unmodifiableList(...)` only prevents adding/removing from the list; if the elements inside (like `CartItem`) are mutable, snapshot/copy them when handing them to an `Order` so later cart edits don't mutate placed orders.
- **Verify program output, not just compilation:** Always manually check printed numbers and states (e.g., confirming a 20% discount on 830 actually prints 664.0).
