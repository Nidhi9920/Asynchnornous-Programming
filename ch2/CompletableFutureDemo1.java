package ch2;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class CompletableFutureDemo1 {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
//        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(
//                new Supplier<Integer>() {
//                    @Override
//                    public Integer get() {
//                        System.out.println("Accessing customer loyalty points data over the network...");
//                        try {
//                            TimeUnit.SECONDS.sleep(4);
//                        } catch (InterruptedException e) {
//                            throw new RuntimeException();
//                        }
//                        return 200;
//                    }
//                }
//        );
        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
            System.out.println("Accessing customer loyalty points data over the network...");
            try {
                TimeUnit.SECONDS.sleep(4);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return 200;
        });


        //Attach a callback to future to the future using thenApply
        CompletableFuture<Integer> futureWithCallback = future.thenApply(result -> {
            //Add bonus point
            int totalPoints = result;
            if (result >= 10 && result >= 100) {
                totalPoints += 10;
            }
            return totalPoints;
        });
        // Manually completing with the last cached data
        futureWithCallback.complete(150);
        System.out.println("Total points " + futureWithCallback.get());
    }
}