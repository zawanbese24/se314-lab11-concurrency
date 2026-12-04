package lab11;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConcurrentStructuresDemo {

    private static final int WRITERS = 2;
    private static final int READERS = 2;
    private static final int WRITES_PER_WRITER = 20;
    private static final int READ_ROUNDS = 100;

    private static final String[][] WORD_BATCHES = {
        {"thread", "safe", "list", "map"},
        {"list", "copy", "thread", "list"},
        {"map", "merge", "thread", "safe"},
        {"copy", "safe", "map", "merge", "list"}
    };

    public static void main(String[] args) throws InterruptedException {
        demoList();
        System.out.println();
        demoMap();
    }

    private static void demoList() throws InterruptedException {
        System.out.println("CopyOnWriteArrayList: " + WRITERS + " writers add " + WRITES_PER_WRITER
                + " values each while " + READERS + " readers iterate");
        List<Integer> list = new CopyOnWriteArrayList<>();
        Thread[] threads = new Thread[WRITERS + READERS];
        for (int w = 0; w < WRITERS; w++) {
            final int id = w + 1;
            threads[w] = new Thread(() -> {
                for (int i = 1; i <= WRITES_PER_WRITER; i++) {
                    list.add(id * 100 + i);
                }
            }, "writer-" + id);
        }
        for (int r = 0; r < READERS; r++) {
            final int id = r + 1;
            threads[WRITERS + r] = new Thread(() -> {
                int largestSnapshot = 0;
                for (int round = 1; round <= READ_ROUNDS; round++) {
                    int seen = 0;
                    for (int value : list) {
                        seen++;
                    }
                    largestSnapshot = Math.max(largestSnapshot, seen);
                }
                System.out.println("  reader-" + id + ": " + READ_ROUNDS + " rounds, largest snapshot = "
                        + largestSnapshot + ", no ConcurrentModificationException");
            }, "reader-" + id);
        }
        startAll(threads);
        joinAll(threads);
        System.out.println("  final list size = " + list.size()
                + " (expected " + WRITERS * WRITES_PER_WRITER + ")");
    }

    private static void demoMap() throws InterruptedException {
        System.out.println("ConcurrentHashMap: " + WORD_BATCHES.length
                + " threads build one shared word count");
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        Thread[] threads = new Thread[WORD_BATCHES.length];
        for (int t = 0; t < WORD_BATCHES.length; t++) {
            final String[] batch = WORD_BATCHES[t];
            threads[t] = new Thread(() -> {
                for (String word : batch) {
                    counts.merge(word, 1, Integer::sum);
                }
            }, "counter-" + (t + 1));
        }
        startAll(threads);
        joinAll(threads);
        StringBuilder line = new StringBuilder("  word counts:");
        for (Map.Entry<String, Integer> entry : new TreeMap<>(counts).entrySet()) {
            line.append(" ").append(entry.getKey()).append("=").append(entry.getValue());
        }
        System.out.println(line);
        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("  total words counted = " + total);
    }

    private static void startAll(Thread[] threads) {
        for (Thread thread : threads) {
            thread.start();
        }
    }

    private static void joinAll(Thread[] threads) throws InterruptedException {
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
