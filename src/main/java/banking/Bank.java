package banking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public final class Bank {
    private final Map<String, BankAccount> accounts = new HashMap<>();

    public BankAccount openAccount(String accountNumber, Customer customer, AccountType type) {
        String number = normalizeAccountNumber(accountNumber);
        if (customer == null) {
            throw new InvalidBankingInputException("Account owner is required.");
        }
        if (type == null) {
            throw new InvalidBankingInputException("Account type is required.");
        }

        if (accounts.containsKey(number)) {
            throw new DuplicateAccountException(number);
        }

        BankAccount account = new BankAccount(number, customer, type);
        accounts.put(number, account);
        return account;
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, LocalDate date) {
        BankAccount sender = requireAccount(fromAccountNumber);
        BankAccount recipient = requireAccount(toAccountNumber);
        if (sender == recipient) {
            throw new InvalidBankingInputException("Transfer requires two different accounts.");
        }

        sender.transferTo(recipient, amount, date);
    }

    public void freezeAccount(String accountNumber) {
        requireAccount(accountNumber).freeze();
    }

    private BankAccount requireAccount(String accountNumber) {
        String number = normalizeAccountNumber(accountNumber);
        BankAccount account = accounts.get(number);
        if (account == null) {
            throw new AccountNotFoundException(number);
        }
        return account;
    }

    private static String normalizeAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidBankingInputException("Account number is required.");
        }
        return accountNumber.strip();
    }
}
