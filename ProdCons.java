
import java.util.concurrent.*;
import java.util.*;
public class ProdCons {
    static BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(10);
    static int POISON = -1;
    public static void main(String[] args) throws Exception {
        ExecutorService consumers = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 3; i++) {
            consumers.submit(() -> {
                try {
                    while (true) {
                        int order = queue.take();
                        if (order == POISON)
                            break;
                        System.out.println("Processed: " + order);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        ExecutorService producers = Executors.newFixedThreadPool(2);
        Future<?> p1 = producers.submit(() -> produce(1));
        Future<?> p2 = producers.submit(() -> produce(101));
        p1.get();
        p2.get();
        for (int i = 0; i < 3; i++) {
            queue.put(POISON);
        }
        producers.shutdown();
        consumers.shutdown();
        consumers.awaitTermination(1, TimeUnit.MINUTES);
        System.out.println("All 200 orders processed.");
    }
    static void produce(int start) {
        try {
            for (int i = start; i < start + 100; i++) {
                queue.put(i);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}