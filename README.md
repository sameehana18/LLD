# LLD (Low-Level Design)

A collection of Low-Level Design assignments and learnings in Java.

## Structure

- `OOPS/assignment1` — Library Management System
- `OOPS/assignment2` — Vehicle Rental System
- `OOPS/assignment3` — Food Ordering System

## How to Compile & Run

Because the packages are defined relative to the `OOPS/` directory (e.g., `package assignment1;`), compile and run from inside `OOPS/` or pass `-cp OOPS` from the root.

### Option 1: From inside `OOPS/` (Recommended)

```bash
cd OOPS
javac assignment1/*.java
java assignment1.Main
```

Replace `assignment1` with `assignment2` or `assignment3` (or any future package) to run other assignments.

### Option 2: From the repo root (`LLD/`)

```bash
javac OOPS/assignment1/*.java
java -cp OOPS assignment1.Main
```
