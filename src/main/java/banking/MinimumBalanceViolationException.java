package banking;

import java.math.BigDecimal;

public final class MinimumBalanceViolationException extends BankingException {
    private static final long serialVersionUID = 1L;

    MinimumBalanceViolationException(BigDecimal minimumBalance) {
        super("Withdrawal would leave the balance below the minimum of " + minimumBalance + " TRY.");
    }
}
