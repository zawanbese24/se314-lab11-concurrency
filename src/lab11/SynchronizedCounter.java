package lab11;

import java.util.concurrent.CountDownLatch;

public class SynchronizedCounter {

    private static final int THREADS = 3;
    private static final int INCREMENTS_PER_THREAD = 100;
    private static final int ROUNDS = 5;

    private static class Counter {

        private int value;

        void increment() {
            value = value + 1;
        }

        synchronized void incrementSafely() {
            value = value + 1;
        }

        int value() {
            return value;
        }
    }

    private static void runRounds(String title, boolean safe) throws InterruptedException {
        System.out.println(title);
        for (int round = 1; round <= ROUNDS; round++) {
            Counter counter = new Counter();
            CountDownLatch startGate = new CountDownLatch(1);
            Thread[] workers = new Thread[THREADS];
            for (int t = 0; t < THREADS; t++) {
                final String name = "worker-" + (t + 1);
                Runnable action = safe ? counter::incrementSafely : counter::increment;
                workers[t] = new Thread(() -> {
                    try {
                        startGate.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                        action.run();
                    }
                }, name);
                workers[t].start();
            }
            startGate.countDown();
            for (Thread worker : workers) {
                worker.join();
            }
            System.out.println("  round " + round + ": counter = " + counter.value()
                    + " (expected " + THREADS * INCREMENTS_PER_THREAD + ")");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        runRounds("without synchronization (3 threads x 100 increments each):", false);
        System.out.println();
        runRounds("with synchronized increment:", true);
    }
}
