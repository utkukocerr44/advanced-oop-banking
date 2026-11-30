# Advanced OOP Banking Project

This project models a bank with checking and savings accounts. It supports account opening with unique account numbers, deposits, withdrawals, transfers, monthly interest, account freezing, and transaction history. JUnit tests exercise these operations.

## Balance rules

Checking accounts must retain a balance of at least 0.00 TRY after a withdrawal or outgoing transfer. Savings accounts must retain at least 500.00 TRY. Both account types open with a zero balance. Deposits and incoming transfers can build the balance.

Call `Bank.transfer(fromAccountNumber, toAccountNumber, amount, date)` to transfer between two accounts at the same bank. A successful transfer records an outgoing entry in the sender's history and an incoming entry in the recipient's history. A rejected transfer leaves both accounts unchanged.

## Monthly interest

Call `BankAccount.applyMonthlyInterest(date)` to credit interest on the current balance at 0.25% for checking accounts or 1.00% for savings accounts. The interest is rounded to the nearest cent, with half cents rounded up. Each application records a transaction, including when the credit rounds to zero. The supplied date must fall in a calendar month later than the last credited month.

## Account freezing

Call `Bank.freezeAccount(accountNumber)` to block withdrawals and outgoing transfers from an account. It can still receive deposits, incoming transfers, and monthly interest. Freezing an already frozen account has the same effect as freezing it once.

## Running the tests

Use JDK 17 or newer and Maven. The project is exercised through its JUnit tests. From the project directory, run:

```sh
mvn test
```

Transaction amounts use `BigDecimal` with two decimal places, and the caller supplies the transaction date.
