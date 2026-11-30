package banking;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class BankAccount {
    private final String number;
    private final Customer owner;
    private final AccountType type;
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal balance = new BigDecimal("0.00");
    private YearMonth lastInterestMonth;
    private AccountState state = AccountState.ACTIVE;

    BankAccount(String number, Customer owner, AccountType type) {
        this.number = number;
        this.owner = owner;
        this.type = type;
    }

    public void deposit(BigDecimal amount, LocalDate date) {
        BigDecimal depositAmount = validateTransaction(amount, date, "Deposit");
        balance = balance.add(depositAmount);
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, depositAmount, date));
    }

    public void withdraw(BigDecimal amount, LocalDate date) {
        BigDecimal withdrawalAmount = validateTransaction(amount, date, "Withdrawal");
        balance = balanceAfterDebit(withdrawalAmount, "Withdrawal");
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, withdrawalAmount, date));
    }

    public void applyMonthlyInterest(LocalDate date) {
        if (date == null) {
            throw new InvalidBankingInputException("Interest date is required.");
        }

        YearMonth month = YearMonth.from(date);
        if (lastInterestMonth != null && !month.isAfter(lastInterestMonth)) {
            throw new InvalidInterestPeriodException(month, lastInterestMonth);
        }

        BigDecimal interest = type.monthlyInterestOn(balance);
        balance = balance.add(interest);
        transactions.add(new Transaction(Transaction.Type.MONTHLY_INTEREST, interest, date));
        lastInterestMonth = month;
    }

    void transferTo(BankAccount recipient, BigDecimal amount, LocalDate date) {
        BigDecimal transferAmount = validateTransaction(amount, date, "Transfer");
        BigDecimal senderBalance = balanceAfterDebit(transferAmount, "Transfer");
        BigDecimal recipientBalance = recipient.balance.add(transferAmount);

        balance = senderBalance;
        recipient.balance = recipientBalance;
        transactions.add(new Transaction(Transaction.Type.TRANSFER_OUT, transferAmount, date));
        recipient.transactions.add(new Transaction(Transaction.Type.TRANSFER_IN, transferAmount, date));
    }

    void freeze() {
        state = AccountState.FROZEN;
    }

    private BigDecimal balanceAfterDebit(BigDecimal amount, String operation) {
        state.checkDebitAllowed(number);
        BigDecimal remainingBalance = balance.subtract(amount);
        BigDecimal minimumBalance = type.minimumBalance();
        if (remainingBalance.compareTo(minimumBalance) < 0) {
            throw new MinimumBalanceViolationException(operation, minimumBalance);
        }
        return remainingBalance;
    }

    private static BigDecimal validateTransaction(BigDecimal amount, LocalDate date, String operation) {
        if (date == null) {
            throw new InvalidBankingInputException(operation + " date is required.");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidBankingInputException(operation + " amount must be positive.");
        }

        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new InvalidBankingInputException(
                    operation + " amount must be representable to two decimal places.");
        }
    }

    public String getNumber() {
        return number;
    }

    public Customer getOwner() {
        return owner;
    }

    public AccountType getType() {
        return type;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean isFrozen() {
        return state == AccountState.FROZEN;
    }

    public List<Transaction> getTransactionHistory() {
        return List.copyOf(transactions);
    }
}
