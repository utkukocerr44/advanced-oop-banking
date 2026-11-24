package banking;

public final class AccountNotFoundException extends BankingException {
    private static final long serialVersionUID = 1L;

    AccountNotFoundException(String accountNumber) {
        super("Account number does not exist: " + accountNumber);
    }
}
