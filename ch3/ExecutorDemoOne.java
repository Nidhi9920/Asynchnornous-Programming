package ch3;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExecutorDemoOne {
    public static void main(String[] args) {
        // Creates an ExecutorService with exactly one worker thread
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        // Submits a Runnable task to the executor
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                String threadName = Thread.currentThread().getName();
                System.out.println(threadName + " executing the task.");
            }
        });
        // Gracefully shuts down the executor
        executorService.shutdown();
    }
}