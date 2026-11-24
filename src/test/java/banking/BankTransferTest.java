package banking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankTransferTest {
    private static final LocalDate DEPOSIT_DATE = LocalDate.of(2026, 11, 18);
    private static final LocalDate TRANSFER_DATE = LocalDate.of(2026, 11, 24);
    private static final BigDecimal SAVINGS_BALANCE = new BigDecimal("600.00");
    private static final BigDecimal CHECKING_BALANCE = new BigDecimal("250.00");
    private static final BigDecimal TRANSFER_AMOUNT = new BigDecimal("100.00");

    private final Bank bank = new Bank();
    private final BankAccount savings = bank.openAccount(
            "S-100", new Customer("C-1", "Aylin Deniz"), AccountType.SAVINGS);
    private final BankAccount checking = bank.openAccount(
            "A-100", new Customer("C-2", "Deniz Kaya"), AccountType.CHECKING);

    @BeforeEach
    void fundAccounts() {
        savings.deposit(SAVINGS_BALANCE, DEPOSIT_DATE);
        checking.deposit(CHECKING_BALANCE, DEPOSIT_DATE);
    }

    @Test
    void transfersFundsWhenTheSenderKeepsTheExactMinimumBalance() {
        bank.transfer("S-100", "A-100", TRANSFER_AMOUNT, TRANSFER_DATE);

        assertEquals(new BigDecimal("500.00"), savings.getBalance());
        assertEquals(new BigDecimal("350.00"), checking.getBalance());
    }

    @Test
    void acceptsAnIncomingTransferBelowTheRecipientsMinimumBalance() {
        BankAccount recipient = bank.openAccount("S-101", savings.getOwner(), AccountType.SAVINGS);

        bank.transfer(" A-100 ", "S-101", CHECKING_BALANCE, TRANSFER_DATE);

        assertEquals(new BigDecimal("0.00"), checking.getBalance());
        assertEquals(CHECKING_BALANCE, recipient.getBalance());
    }

    @Test
    void recordsTheTransferInBothAccountHistories() {
        bank.transfer("S-100", "A-100", TRANSFER_AMOUNT, TRANSFER_DATE);

        assertTransferEntry(savings, Transaction.Type.TRANSFER_OUT);
        assertTransferEntry(checking, Transaction.Type.TRANSFER_IN);
    }

    @Test
    void preservesBothBalancesAndHistoriesWhenTheSenderWouldFallBelowItsMinimum() {
        List<Transaction> savingsHistory = savings.getTransactionHistory();
        List<Transaction> checkingHistory = checking.getTransactionHistory();

        assertThrows(MinimumBalanceViolationException.class,
                () -> bank.transfer("S-100", "A-100", new BigDecimal("100.01"), TRANSFER_DATE));

        assertEquals(SAVINGS_BALANCE, savings.getBalance());
        assertEquals(CHECKING_BALANCE, checking.getBalance());
        assertEquals(savingsHistory, savings.getTransactionHistory());
        assertEquals(checkingHistory, checking.getTransactionHistory());
    }

    @ParameterizedTest
    @CsvSource({"missing, A-100", "S-100, missing"})
    void rejectsAnUnknownSenderOrRecipient(String from, String to) {
        assertThrows(AccountNotFoundException.class, () -> bank.transfer(from, to, TRANSFER_AMOUNT, TRANSFER_DATE));
    }

    @ParameterizedTest
    @CsvSource({", A-100", "S-100, ", "'  ', A-100", "S-100, ''"})
    void rejectsAMissingSenderOrRecipientNumber(String from, String to) {
        assertThrows(InvalidBankingInputException.class,
                () -> bank.transfer(from, to, TRANSFER_AMOUNT, TRANSFER_DATE));
    }

    @Test
    void rejectsATransferToTheSameAccount() {
        assertThrows(InvalidBankingInputException.class,
                () -> bank.transfer("S-100", " S-100 ", TRANSFER_AMOUNT, TRANSFER_DATE));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-5", "0.001"})
    void rejectsAnInvalidTransferAmount(BigDecimal amount) {
        assertThrows(InvalidBankingInputException.class,
                () -> bank.transfer("S-100", "A-100", amount, TRANSFER_DATE));
    }

    @Test
    void rejectsAMissingTransferDate() {
        assertThrows(InvalidBankingInputException.class,
                () -> bank.transfer("S-100", "A-100", TRANSFER_AMOUNT, null));
    }

    private static void assertTransferEntry(BankAccount account, Transaction.Type type) {
        List<Transaction> history = account.getTransactionHistory();
        assertEquals(2, history.size());
        Transaction entry = history.get(1);
        assertEquals(type, entry.getType());
        assertEquals(TRANSFER_AMOUNT, entry.getAmount());
        assertEquals(TRANSFER_DATE, entry.getDate());
    }
}
