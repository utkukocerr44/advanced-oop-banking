# Advanced OOP Banking Project

This project models a bank with checking and savings accounts. It supports account opening with unique account numbers, deposits, withdrawals, and transaction history. JUnit tests exercise these operations.

## Withdrawal rules

Checking accounts must retain a balance of at least 0.00 TRY after a withdrawal. Savings accounts must retain at least 500.00 TRY. Both account types open with a zero balance, and deposits can build the balance toward the withdrawal threshold.

## Running the tests

Use JDK 17 or newer and Maven. From the project directory, run:

```sh
mvn test
```

Transaction amounts use `BigDecimal` with two decimal places, and the caller supplies the transaction date.
