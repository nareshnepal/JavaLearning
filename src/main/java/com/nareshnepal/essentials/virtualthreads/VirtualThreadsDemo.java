package com.nareshnepal.essentials.virtualthreads;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Simple Java 21 virtual threads demo.
 * Run main() and compare many lightweight virtual threads vs platform threads.
 */
public class VirtualThreadsDemo {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Virtual Threads Demo ===");

        // 1) Start one virtual thread
        Thread vThread = Thread.ofVirtual().start(() -> {
            System.out.println("Hello from: " + Thread.currentThread());
        });
        vThread.join();

        // 2) Run many virtual threads (cheap; try 10_000)
        long start = System.currentTimeMillis();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10_000; i++) {
                int taskId = i;
                executor.submit(() -> {
                    try {
                        // Simulate blocking I/O (virtual threads shine here)
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    if (taskId % 2000 == 0) {
                        System.out.println("Done task " + taskId + " on " + Thread.currentThread());
                    }
                });
            }
        } // executor.close() waits for all tasks
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("Finished 10,000 virtual threads in " + elapsed + " ms");
        System.out.println("Is virtual? " + Thread.ofVirtual().unstarted(() -> {}).isVirtual());
    }
}
