package banking;

import java.math.BigDecimal;

public enum AccountType {
    CHECKING("0.00"),
    SAVINGS("500.00");

    private final BigDecimal minimumBalance;

    AccountType(String minimumBalance) {
        this.minimumBalance = new BigDecimal(minimumBalance);
    }

    BigDecimal minimumBalance() {
        return minimumBalance;
    }
}
