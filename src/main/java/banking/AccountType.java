package banking;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum AccountType {
    CHECKING("0.00", "0.0025"),
    SAVINGS("500.00", "0.01");

    private final BigDecimal minimumBalance;
    private final BigDecimal monthlyInterestRate;

    AccountType(String minimumBalance, String monthlyInterestRate) {
        this.minimumBalance = new BigDecimal(minimumBalance);
        this.monthlyInterestRate = new BigDecimal(monthlyInterestRate);
    }

    BigDecimal minimumBalance() {
        return minimumBalance;
    }

    BigDecimal monthlyInterestOn(BigDecimal balance) {
        return balance.multiply(monthlyInterestRate).setScale(2, RoundingMode.HALF_UP);
    }
}
