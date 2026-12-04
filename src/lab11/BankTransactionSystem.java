package lab11;

import java.util.concurrent.ThreadLocalRandom;

public class BankTransactionSystem {

    private static final int CLIENTS = 5;
    private static final int OPERATIONS_PER_CLIENT = 20;
    private static final long OPENING_BALANCE = 50;
    private static final long MIN_AMOUNT = 10;
    private static final long MAX_AMOUNT = 100;

    private static class BankAccount {

        private long balance;

        BankAccount(long openingBalance) {
            this.balance = openingBalance;
        }

        synchronized void deposit(long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be positive");
            }
            balance = balance + amount;
        }

        synchronized boolean withdraw(long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be positive");
            }
            if (balance < amount) {
                return false;
            }
            balance = balance - amount;
            return true;
        }

        synchronized long balance() {
            return balance;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BankAccount account = new BankAccount(OPENING_BALANCE);
        long[] appliedByClient = new long[CLIENTS];
        Thread[] clients = new Thread[CLIENTS];
        for (int c = 0; c < CLIENTS; c++) {
            final int index = c;
            clients[c] = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                long applied = 0;
                int deposits = 0;
                int withdrawals = 0;
                int rejected = 0;
                for (int op = 1; op <= OPERATIONS_PER_CLIENT; op++) {
                    long amount = random.nextLong(MIN_AMOUNT, MAX_AMOUNT + 1);
                    if (random.nextBoolean()) {
                        account.deposit(amount);
                        applied += amount;
                        deposits++;
                    } else if (account.withdraw(amount)) {
                        applied -= amount;
                        withdrawals++;
                    } else {
                        rejected++;
                    }
                }
                appliedByClient[index] = applied;
                System.out.println("  client-" + (index + 1) + ": " + deposits + " deposits, "
                        + withdrawals + " withdrawals, " + rejected + " rejected, applied net = " + applied);
            }, "client-" + (c + 1));
        }
        for (Thread client : clients) {
            client.start();
        }
        for (Thread client : clients) {
            client.join();
        }
        long expected = OPENING_BALANCE;
        for (long applied : appliedByClient) {
            expected += applied;
        }
        System.out.println("opening balance = " + OPENING_BALANCE);
        System.out.println("closing balance = " + account.balance());
        System.out.println("balance from applied transactions = " + expected);
        String verdict = account.balance() == expected
                ? "account balance is consistent"
                : "ACCOUNT BALANCE MISMATCH";
        System.out.println(verdict);
    }
}
