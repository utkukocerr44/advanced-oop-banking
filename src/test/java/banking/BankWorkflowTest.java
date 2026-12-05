package banking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static banking.Transaction.Type.DEPOSIT;
import static banking.Transaction.Type.MONTHLY_INTEREST;
import static banking.Transaction.Type.TRANSFER_IN;
import static banking.Transaction.Type.TRANSFER_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankWorkflowTest {
    @Test
    void creditsTransferredFundsAndInterestWhileBlockingDebitsOnAFrozenAccount() {
        Bank bank = new Bank();
        Customer customer = new Customer("C-1", "Aylin Deniz");
        BankAccount checking = bank.openAccount("A-100", customer, AccountType.CHECKING);
        BankAccount savings = bank.openAccount("S-100", customer, AccountType.SAVINGS);
        LocalDate depositDate = LocalDate.of(2026, 12, 1);
        LocalDate transferDate = depositDate.plusDays(1);
        LocalDate interestDate = transferDate.plusDays(1);
        LocalDate debitDate = interestDate.plusDays(1);

        checking.deposit(new BigDecimal("1000.00"), depositDate);
        bank.freezeAccount(savings.getNumber());
        bank.transfer(checking.getNumber(), savings.getNumber(), new BigDecimal("600.00"), transferDate);
        savings.applyMonthlyInterest(interestDate);

        BigDecimal debitAmount = new BigDecimal("75.00");
        assertThrows(FrozenAccountException.class, () -> savings.withdraw(debitAmount, debitDate));
        assertThrows(FrozenAccountException.class,
                () -> bank.transfer(savings.getNumber(), checking.getNumber(), debitAmount, debitDate));

        assertEquals(new BigDecimal("400.00"), checking.getBalance());
        assertEquals(new BigDecimal("606.00"), savings.getBalance());
        assertEquals(List.of(DEPOSIT, TRANSFER_OUT), transactionTypes(checking));
        assertEquals(List.of(TRANSFER_IN, MONTHLY_INTEREST), transactionTypes(savings));
    }

    private static List<Transaction.Type> transactionTypes(BankAccount account) {
        return account.getTransactionHistory().stream().map(Transaction::getType).toList();
    }
}
