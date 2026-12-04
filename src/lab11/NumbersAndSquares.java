package lab11;

public class NumbersAndSquares {

    private static final long PRINT_PAUSE_MILLIS = 5;

    private static class NumberThread extends Thread {

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                report("number: " + i);
            }
        }
    }

    private static class SquareTask implements Runnable {

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                report("square of " + i + " = " + (i * i));
            }
        }
    }

    private static void report(String message) {
        System.out.println("[" + Thread.currentThread().getName() + "] " + message);
        try {
            Thread.sleep(PRINT_PAUSE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread numbers = new NumberThread();
        numbers.setName("numbers");
        Thread squares = new Thread(new SquareTask(), "squares");
        numbers.start();
        squares.start();
        numbers.join();
        squares.join();
        System.out.println("[" + Thread.currentThread().getName() + "] both threads finished");
    }
}
