# SE-314 Software Construction — Lab 11: Concurrency

Java solutions for SE-314 (Software Construction), Lab 11 — Concurrency.
Student: **Zeeshan Haider Awan** — Registration No **503860** — BESE-15 A.

## Tasks

1. **Introduction to Multithreading** — `src/lab11/NumbersAndSquares.java`
   One thread extends `Thread` and prints the numbers 1–10; the other is a `Runnable`
   that prints the squares 1–10. Both run concurrently and their output interleaves.
2. **Thread Synchronization** — `src/lab11/SynchronizedCounter.java`
   Three threads each increment a shared counter 100 times. Unsynchronized rounds lose
   updates (final value below 300, different every run); the `synchronized` increment
   always ends at exactly 300.
3. **Concurrent Data Structures** — `src/lab11/ConcurrentStructuresDemo.java`
   Reader threads iterate a `CopyOnWriteArrayList` while writer threads append to it
   (no `ConcurrentModificationException`, no explicit locks), and four threads build one
   shared `ConcurrentHashMap` word count with atomic `merge()` calls.
4. **Bank Transaction System** — `src/lab11/BankTransactionSystem.java`
   Five client threads perform random deposits and withdrawals on one account through
   `synchronized` methods. Withdrawals that would overdraw are refused and are not
   counted, so the closing balance always equals the opening balance plus the applied
   transactions; the program verifies this after all clients finish.

## Build and run

```sh
javac -d build src/lab11/*.java
java -cp build lab11.NumbersAndSquares
java -cp build lab11.SynchronizedCounter
java -cp build lab11.ConcurrentStructuresDemo
java -cp build lab11.BankTransactionSystem
```

Captured sample runs of each program are in [`outputs/`](outputs/).
