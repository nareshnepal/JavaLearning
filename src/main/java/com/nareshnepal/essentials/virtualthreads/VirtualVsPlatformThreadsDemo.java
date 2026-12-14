package com.nareshnepal.essentials.virtualthreads;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Second example: virtual threads vs platform threads for blocking work.
 * Shows why virtual threads win when tasks wait (I/O / sleep).
 */
public class VirtualVsPlatformThreadsDemo {

    private static final int TASKS = 2_000;
    private static final long BLOCK_MS = 50;

    public static void main(String[] args) {
        System.out.println("=== Virtual vs Platform Threads ===");
        System.out.println("Tasks: " + TASKS + ", each blocks " + BLOCK_MS + " ms\n");

        long platformMs = runWithPlatformThreads();
        long virtualMs = runWithVirtualThreads();

        System.out.println("\nPlatform threads (fixed pool of 50): " + platformMs + " ms");
        System.out.println("Virtual threads (one per task):      " + virtualMs + " ms");
        double speedup = (double) platformMs / Math.max(virtualMs, 1);
        System.out.printf("Virtual was ~%.1fx faster here%n", speedup);
    }

    private static long runWithPlatformThreads() {
        System.out.println("Running with platform thread pool...");
        return measure(Executors.newFixedThreadPool(50));
    }

    private static long runWithVirtualThreads() {
        System.out.println("Running with virtual threads...");
        return measure(Executors.newVirtualThreadPerTaskExecutor());
    }

    private static long measure(ExecutorService executor) {
        long start = System.nanoTime();
        try (executor) {
            for (int i = 0; i < TASKS; i++) {
                executor.submit(VirtualVsPlatformThreadsDemo::simulateBlockingIo);
            }
        }
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }

    /** Pretend HTTP / DB call that blocks the thread. */
    private static void simulateBlockingIo() {
        try {
            Thread.sleep(BLOCK_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
