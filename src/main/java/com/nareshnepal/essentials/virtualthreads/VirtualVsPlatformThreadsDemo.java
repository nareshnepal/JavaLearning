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

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Virtual vs Platform Threads ===");
        System.out.println("Tasks: " + TASKS + ", each blocks " + BLOCK_MS + " ms\n");

        long platformMs = runWithPlatformThreads();
        long virtualMs = runWithVirtualThreads();

        System.out.println("\nPlatform threads (fixed pool of 50): " + platformMs + " ms");
        System.out.println("Virtual threads (one per task):      " + virtualMs + " ms");
        System.out.println("Virtual was ~" + (platformMs / Math.max(virtualMs, 1)) + "x faster here");
    }

    private static long runWithPlatformThreads() throws InterruptedException {
        System.out.println("Running with platform thread pool...");
        long start = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(50);
        try {
            for (int i = 0; i < TASKS; i++) {
                executor.submit(VirtualVsPlatformThreadsDemo::simulateBlockingIo);
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.MINUTES);
        }
        return System.currentTimeMillis() - start;
    }

    private static long runWithVirtualThreads() throws InterruptedException {
        System.out.println("Running with virtual threads...");
        long start = System.currentTimeMillis();
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        try {
            for (int i = 0; i < TASKS; i++) {
                executor.submit(VirtualVsPlatformThreadsDemo::simulateBlockingIo);
            }
        } finally {
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.MINUTES);
        }
        return System.currentTimeMillis() - start;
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
