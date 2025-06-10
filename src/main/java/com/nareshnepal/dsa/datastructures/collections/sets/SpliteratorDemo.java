package com.nareshnepal.dsa.datastructures.collections.sets;

import java.util.*;
import java.util.stream.*;
import java.util.function.Consumer;

public class SpliteratorDemo {

    public static void main(String[] args) {
        System.out.println("1. Bulk Traversal (forEachRemaining):");
        bulkTraversal();

        System.out.println("\n2. Fine-Grained Traversal (tryAdvance):");
        fineGrainedTraversal();

        System.out.println("\n3. Size Estimation (estimateSize):");
        sizeEstimation();

        System.out.println("\n4. Traversal Characteristics:");
        traversalCharacteristics();

        System.out.println("\n5. Parallel Splitting (trySplit):");
        parallelSplitting();

        System.out.println("\n6. Custom Spliterator Demo:");
        customSpliteratorDemo();
    }

    // 1. Bulk Traversal using forEachRemaining
    public static void bulkTraversal() {
        Set<String> names = new HashSet<>(List.of("Alice", "Bob", "Carol", "Dave"));
        Spliterator<String> spl = names.spliterator();
        spl.forEachRemaining(System.out::println);
    }

    // 2. Fine-Grained Traversal using tryAdvance
    public static void fineGrainedTraversal() {
        Set<String> names = new HashSet<>(List.of("Alice", "Bob", "Carol", "Dave"));
        Spliterator<String> spl = names.spliterator();
        while (spl.tryAdvance(name -> System.out.println("  " + name))) {
            // one element at a time
        }
    }

    // 3. Size Estimation with estimateSize
    public static void sizeEstimation() {
        Set<String> names = new HashSet<>(List.of("Alice", "Bob", "Carol", "Dave"));
        Spliterator<String> spl = names.spliterator();
        System.out.println("  Remaining: " + spl.estimateSize());
        spl.tryAdvance(n -> {});
        System.out.println("  After one advance: " + spl.estimateSize());
    }

    // 4. Traversal Characteristics
    public static void traversalCharacteristics() {
        Set<String> names = new HashSet<>(List.of("Alice", "Bob", "Carol", "Dave"));
        Spliterator<String> spl = names.spliterator();
        int c = spl.characteristics();
        System.out.println("  ORDERED?   " + ((c & Spliterator.ORDERED) != 0));
        System.out.println("  DISTINCT?  " + ((c & Spliterator.DISTINCT) != 0));
        System.out.println("  SIZED?     " + ((c & Spliterator.SIZED) != 0));
        System.out.println("  IMMUTABLE? " + ((c & Spliterator.IMMUTABLE) != 0));
    }

    // 5. Parallel Splitting using trySplit
    public static void parallelSplitting() {
        List<Integer> nums = IntStream.rangeClosed(1, 20).boxed().toList();
        Spliterator<Integer> sp1 = nums.spliterator();
        Spliterator<Integer> sp2 = sp1.trySplit();
        System.out.print("  First half: "); sp1.forEachRemaining(n -> System.out.print(n + " "));
        System.out.print("\n  Second half: "); sp2.forEachRemaining(n -> System.out.print(n + " "));
        System.out.println();
    }

    // 6. Custom Spliterator: RangeSpliterator
    public static void customSpliteratorDemo() {
        RangeSpliterator rs = new RangeSpliterator(0, 10);
        Spliterator<Integer> part = rs.trySplit();
        System.out.print("  Part1: "); part.forEachRemaining(n -> System.out.print(n + " "));
        System.out.print("\n  Part2: "); rs.forEachRemaining(n -> System.out.print(n + " "));
        System.out.println();
    }

    // Custom Spliterator implementation
    static class RangeSpliterator implements Spliterator<Integer> {
        private int current, end;
        public RangeSpliterator(int start, int end) {
            this.current = start;
            this.end = end;
        }
        @Override
        public boolean tryAdvance(Consumer<? super Integer> action) {
            if (current < end) {
                action.accept(current++);
                return true;
            }
            return false;
        }
        @Override
        public Spliterator<Integer> trySplit() {
            int remaining = end - current;
            if (remaining <= 1) return null;
            int mid = current + remaining / 2;
            RangeSpliterator prefix = new RangeSpliterator(current, mid);
            this.current = mid;
            return prefix;
        }
        @Override
        public long estimateSize() {
            return end - current;
        }
        @Override
        public int characteristics() {
            return DISTINCT | ORDERED | SIZED | SUBSIZED | NONNULL | IMMUTABLE;
        }
    }
}
