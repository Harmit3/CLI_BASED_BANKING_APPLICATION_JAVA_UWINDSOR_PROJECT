package Bank;

public class AccountTest {
    public static void main(String[] args) throws Exception {
        Customer customer = new Customer("1", "", "Test", "User", "", "", "", "", "");
        Account<?> a = new CheckingAccount("10", customer, 100);
        Account<?> b = new SavingsAccount("20", customer, 0);
        a.deposit(20);
        a.withdraw(10);
        a.transfer(b, 30);
        assert a.getBalance() == 80 && b.getBalance() == 30;
        try {
            b.transfer(a, 31);
            throw new AssertionError("Overdraft accepted");
        } catch (InsufficientFundsException expected) {}
        for (double invalid : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            try {
                a.deposit(invalid);
                throw new AssertionError("Invalid deposit accepted");
            } catch (InvalidAmountException expected) {}
        }
        try {
            a.transfer(a, 1);
            throw new AssertionError("Self-transfer accepted");
        } catch (InvalidAmountException expected) {}
        a.getTransactions().clear();
        assert a.getTransactions().size() == 4 && b.getTransactions().size() == 2;
        assert a.getBalance() == 80 && b.getBalance() == 30;
    }
}
