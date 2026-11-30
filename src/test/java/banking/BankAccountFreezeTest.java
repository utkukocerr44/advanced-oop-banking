package banking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankAccountFreezeTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);
    private static final BigDecimal SAVINGS_BALANCE = new BigDecimal("600.00");
    private static final BigDecimal CHECKING_BALANCE = new BigDecimal("250.00");
    private static final BigDecimal AMOUNT = new BigDecimal("50.00");

    private final Bank bank = new Bank();
    private final Customer customer = new Customer("C-1", "Aylin Deniz");
    private final BankAccount savings = bank.openAccount("S-100", customer, AccountType.SAVINGS);
    private final BankAccount checking = bank.openAccount("A-100", customer, AccountType.CHECKING);

    @BeforeEach
    void fundAccounts() {
        savings.deposit(SAVINGS_BALANCE, DATE);
        checking.deposit(CHECKING_BALANCE, DATE);
    }

    @Test
    void opensAccountsInTheActiveState() {
        assertFalse(savings.isFrozen());
    }

    @Test
    void freezesTheAccountWithTheSuppliedNumber() {
        bank.freezeAccount(" S-100 ");

        assertTrue(savings.isFrozen());
        assertFalse(checking.isFrozen());
    }

    @Test
    void leavesAnAccountFrozenWhenAskedToFreezeItAgain() {
        bank.freezeAccount("S-100");

        bank.freezeAccount("S-100");

        assertTrue(savings.isFrozen());
    }

    @Test
    void rejectsFreezingAnUnknownAccount() {
        assertThrows(AccountNotFoundException.class, () -> bank.freezeAccount("missing"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void rejectsFreezingWithAMissingAccountNumber(String accountNumber) {
        assertThrows(InvalidBankingInputException.class, () -> bank.freezeAccount(accountNumber));
    }

    @Test
    void rejectsAWithdrawalFromAFrozenAccountWithoutChangingIt() {
        bank.freezeAccount("S-100");
        List<Transaction> history = savings.getTransactionHistory();

        assertThrows(FrozenAccountException.class, () -> savings.withdraw(AMOUNT, DATE));

        assertEquals(SAVINGS_BALANCE, savings.getBalance());
        assertEquals(history, savings.getTransactionHistory());
    }

    @Test
    void rejectsATransferFromAFrozenAccountWithoutChangingEitherAccount() {
        bank.freezeAccount("S-100");
        List<Transaction> savingsHistory = savings.getTransactionHistory();
        List<Transaction> checkingHistory = checking.getTransactionHistory();

        assertThrows(FrozenAccountException.class, () -> bank.transfer("S-100", "A-100", AMOUNT, DATE));

        assertEquals(SAVINGS_BALANCE, savings.getBalance());
        assertEquals(CHECKING_BALANCE, checking.getBalance());
        assertEquals(savingsHistory, savings.getTransactionHistory());
        assertEquals(checkingHistory, checking.getTransactionHistory());
    }

    @Test
    void acceptsADepositIntoAFrozenAccount() {
        bank.freezeAccount("S-100");

        savings.deposit(AMOUNT, DATE);

        assertEquals(new BigDecimal("650.00"), savings.getBalance());
    }

    @Test
    void acceptsAnIncomingTransferIntoAFrozenAccount() {
        bank.freezeAccount("S-100");

        bank.transfer("A-100", "S-100", AMOUNT, DATE);

        assertEquals(new BigDecimal("200.00"), checking.getBalance());
        assertEquals(new BigDecimal("650.00"), savings.getBalance());
    }

    @Test
    void creditsMonthlyInterestToAFrozenAccount() {
        bank.freezeAccount("S-100");

        savings.applyMonthlyInterest(DATE);

        assertEquals(new BigDecimal("606.00"), savings.getBalance());
    }
}
