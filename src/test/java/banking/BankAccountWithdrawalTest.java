package banking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static banking.AccountType.CHECKING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountWithdrawalTest {
    private static final LocalDate DEPOSIT_DATE = LocalDate.of(2026, 11, 18);
    private static final LocalDate WITHDRAWAL_DATE = LocalDate.of(2026, 11, 23);
    private static final BigDecimal STARTING_BALANCE = new BigDecimal("600.00");

    @ParameterizedTest
    @CsvSource({
        "CHECKING, 200.00, 400.00",
        "CHECKING, 600.00, 0.00",
        "SAVINGS, 50.00, 550.00",
        "SAVINGS, 100.00, 500.00"
    })
    void deductsWithdrawalsThatLeaveAtLeastTheMinimumBalance(
            AccountType type, BigDecimal amount, BigDecimal expectedBalance) {
        BankAccount account = fundedAccount(type);

        account.withdraw(amount, WITHDRAWAL_DATE);

        assertEquals(expectedBalance, account.getBalance());
    }

    @ParameterizedTest
    @CsvSource({
        "CHECKING, 600.01",
        "SAVINGS, 100.01",
        "SAVINGS, 200.00"
    })
    void rejectsWithdrawalsBelowTheMinimumWithoutChangingTheAccount(AccountType type, BigDecimal amount) {
        BankAccount account = fundedAccount(type);
        List<Transaction> history = account.getTransactionHistory();

        assertThrows(MinimumBalanceViolationException.class, () -> account.withdraw(amount, WITHDRAWAL_DATE));

        assertEquals(STARTING_BALANCE, account.getBalance());
        assertEquals(history, account.getTransactionHistory());
    }

    @Test
    void recordsTheWithdrawalAmountAndSuppliedDate() {
        BankAccount account = fundedAccount(CHECKING);

        account.withdraw(new BigDecimal("123.450"), WITHDRAWAL_DATE);

        List<Transaction> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        Transaction withdrawal = history.get(1);
        assertEquals(Transaction.Type.WITHDRAWAL, withdrawal.getType());
        assertEquals(new BigDecimal("123.45"), withdrawal.getAmount());
        assertEquals(WITHDRAWAL_DATE, withdrawal.getDate());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-5", "0.001"})
    void rejectsInvalidWithdrawalAmountsWithoutChangingTheAccount(BigDecimal amount) {
        BankAccount account = fundedAccount(CHECKING);
        List<Transaction> history = account.getTransactionHistory();

        assertThrows(InvalidBankingInputException.class, () -> account.withdraw(amount, WITHDRAWAL_DATE));

        assertEquals(STARTING_BALANCE, account.getBalance());
        assertEquals(history, account.getTransactionHistory());
    }

    @Test
    void rejectsAMissingWithdrawalDateWithoutChangingTheAccount() {
        BankAccount account = fundedAccount(CHECKING);
        List<Transaction> history = account.getTransactionHistory();

        assertThrows(InvalidBankingInputException.class, () -> account.withdraw(new BigDecimal("10.00"), null));

        assertEquals(STARTING_BALANCE, account.getBalance());
        assertEquals(history, account.getTransactionHistory());
    }

    private static BankAccount fundedAccount(AccountType type) {
        BankAccount account = new Bank().openAccount("A-100", new Customer("C-1", "Aylin Deniz"), type);
        account.deposit(STARTING_BALANCE, DEPOSIT_DATE);
        return account;
    }
}
