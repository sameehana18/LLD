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