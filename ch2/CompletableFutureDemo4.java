package ch2;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class CompletableFutureDemo4 {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
//        String customerCode = "";
        String customerCode = "ABC123";
        //retrieve number of points from remote database call
        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
            if(customerCode.isEmpty()){
                throw new IllegalArgumentException("Customer code cannot be empty");
            }else{
                System.out.println("Accessing customer loyalty points data over the network...");
                try {
                    TimeUnit.SECONDS.sleep(4);
                }catch (InterruptedException e){
                    throw new RuntimeException(e);
                }
                return 200;
            }
        }).handle((result, ex) -> {
            if(ex != null){
                System.out.println("There was an exception - " + ex.getMessage());
                return -1;
            }
            return result;
        });
        System.out.println("Total points " + future.get());
    }
}