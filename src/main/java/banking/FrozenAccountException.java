package banking;

public final class FrozenAccountException extends BankingException {
    private static final long serialVersionUID = 1L;

    FrozenAccountException(String accountNumber) {
        super("Account " + accountNumber + " is frozen. Withdrawals and outgoing transfers are blocked.");
    }
}
