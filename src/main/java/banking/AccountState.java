package banking;

enum AccountState {
    ACTIVE {
        @Override
        void checkDebitAllowed(String accountNumber) {
            // Active accounts can proceed to the balance check.
        }
    },
    FROZEN {
        @Override
        void checkDebitAllowed(String accountNumber) {
            throw new FrozenAccountException(accountNumber);
        }
    };

    abstract void checkDebitAllowed(String accountNumber);
}
