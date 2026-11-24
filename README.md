# Advanced OOP Banking Project

This project models a bank with checking and savings accounts. It supports account opening with unique account numbers, deposits, withdrawals, transfers, and transaction history. JUnit tests exercise these operations.

## Balance rules

Checking accounts must retain a balance of at least 0.00 TRY after a withdrawal or outgoing transfer. Savings accounts must retain at least 500.00 TRY. Both account types open with a zero balance. Deposits and incoming transfers can build the balance.

Call `Bank.transfer(fromAccountNumber, toAccountNumber, amount, date)` to transfer between two accounts at the same bank. A successful transfer records an outgoing entry in the sender's history and an incoming entry in the recipient's history. A rejected transfer leaves both accounts unchanged.

## Running the tests

Use JDK 17 or newer and Maven. The project is exercised through its JUnit tests. From the project directory, run:

```sh
mvn test
```

Transaction amounts use `BigDecimal` with two decimal places, and the caller supplies the transaction date.
