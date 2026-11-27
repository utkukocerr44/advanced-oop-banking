package banking;

import java.time.YearMonth;

public final class InvalidInterestPeriodException extends BankingException {
    private static final long serialVersionUID = 1L;

    InvalidInterestPeriodException(YearMonth requestedMonth, YearMonth lastInterestMonth) {
        super("Interest month " + requestedMonth + " must be after the last credited month " + lastInterestMonth + ".");
    }
}
