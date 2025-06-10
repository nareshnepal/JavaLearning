package com.nareshnepal.essentials.projectreactor;

import reactor.core.publisher.Flux;
import reactor.core.publisher.BaseSubscriber;
import org.reactivestreams.Subscription;

import java.time.Duration;

public class BackpressureDemo {

    public static void main(String[] args) throws InterruptedException {
        Flux<Long> flux = Flux
                .interval(Duration.ofMillis(100))  // emit 1 item every 100ms
                .take(10)                          // only emit 10 items
                .doOnNext(i -> System.out.println("[Flux] Emitted: " + i));

        flux.subscribe(new BaseSubscriber<>() {

            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                System.out.println("[Subscriber] Subscribed");
                request(1);  // ask for the first item
            }

            @Override
            protected void hookOnNext(Long value) {
                System.out.println("[Subscriber] Received: " + value);

                try {
                    // Simulate slow processing
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                request(1);  // explicitly request the next item
            }

            @Override
            protected void hookOnComplete() {
                System.out.println("[Subscriber] Completed");
            }

            @Override
            protected void hookOnError(Throwable throwable) {
                System.out.println("[Subscriber] Error: " + throwable.getMessage());
            }
        });

        // Keep the main thread alive to see the full output
        Thread.sleep(5000);
    }
}
