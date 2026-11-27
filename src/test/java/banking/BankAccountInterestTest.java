package banking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static banking.AccountType.CHECKING;
import static banking.AccountType.SAVINGS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankAccountInterestTest {
    private static final LocalDate INTEREST_DATE = LocalDate.of(2026, 11, 27);

    @ParameterizedTest
    @CsvSource({"CHECKING, 1002.50", "SAVINGS, 1010.00"})
    void creditsInterestAtTheAccountsMonthlyRate(AccountType type, BigDecimal expectedBalance) {
        BankAccount account = fundedAccount(type, "1000.00");

        account.applyMonthlyInterest(INTEREST_DATE);

        assertEquals(expectedBalance, account.getBalance());
    }

    @ParameterizedTest
    @CsvSource({"201.99, 202.49", "202.00, 202.51"})
    void roundsInterestToTheNearestCentWithHalfCentsRoundedUp(String deposit, BigDecimal expectedBalance) {
        BankAccount account = fundedAccount(CHECKING, deposit);

        account.applyMonthlyInterest(INTEREST_DATE);

        assertEquals(expectedBalance, account.getBalance());
    }

    @Test
    void recordsTheCreditedInterestAndSuppliedDate() {
        BankAccount account = fundedAccount(SAVINGS, "1000.00");

        account.applyMonthlyInterest(INTEREST_DATE);

        List<Transaction> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        Transaction interest = history.get(1);
        assertEquals(Transaction.Type.MONTHLY_INTEREST, interest.getType());
        assertEquals(new BigDecimal("10.00"), interest.getAmount());
        assertEquals(INTEREST_DATE, interest.getDate());
    }

    @Test
    void recordsZeroInterestWhenTheCalculatedAmountRoundsToZero() {
        BankAccount account = fundedAccount(CHECKING, "1.00");

        account.applyMonthlyInterest(INTEREST_DATE);

        assertEquals(new BigDecimal("1.00"), account.getBalance());
        assertEquals(new BigDecimal("0.00"), account.getTransactionHistory().get(1).getAmount());
    }

    @Test
    void calculatesNextMonthsInterestOnTheUpdatedBalance() {
        BankAccount account = fundedAccount(SAVINGS, "1000.00");

        account.applyMonthlyInterest(INTEREST_DATE);
        account.applyMonthlyInterest(INTEREST_DATE.plusMonths(1));

        assertEquals(new BigDecimal("1020.10"), account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-11-28", "2026-10-31"})
    void rejectsInterestForTheSameOrAnEarlierMonthWithoutChangingTheAccount(LocalDate date) {
        BankAccount account = fundedAccount(SAVINGS, "1000.00");
        account.applyMonthlyInterest(INTEREST_DATE);
        List<Transaction> history = account.getTransactionHistory();

        assertThrows(InvalidInterestPeriodException.class, () -> account.applyMonthlyInterest(date));

        assertEquals(new BigDecimal("1010.00"), account.getBalance());
        assertEquals(history, account.getTransactionHistory());
    }

    @Test
    void rejectsAMissingInterestDateWithoutChangingTheAccount() {
        BankAccount account = fundedAccount(SAVINGS, "1000.00");
        List<Transaction> history = account.getTransactionHistory();

        assertThrows(InvalidBankingInputException.class, () -> account.applyMonthlyInterest(null));

        assertEquals(new BigDecimal("1000.00"), account.getBalance());
        assertEquals(history, account.getTransactionHistory());
    }

    private static BankAccount fundedAccount(AccountType type, String amount) {
        BankAccount account = new Bank().openAccount("A-100", new Customer("C-1", "Aylin Deniz"), type);
        account.deposit(new BigDecimal(amount), INTEREST_DATE.minusMonths(2));
        return account;
    }
}
