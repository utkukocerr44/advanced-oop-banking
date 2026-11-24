package banking;

import java.math.BigDecimal;

public final class MinimumBalanceViolationException extends BankingException {
    private static final long serialVersionUID = 1L;

    MinimumBalanceViolationException(String operation, BigDecimal minimumBalance) {
        super(operation + " would leave the balance below the minimum of " + minimumBalance + " TRY.");
    }
}
