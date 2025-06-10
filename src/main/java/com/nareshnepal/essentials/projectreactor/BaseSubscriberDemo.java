package com.nareshnepal.essentials.projectreactor;

import reactor.core.publisher.Flux;
import reactor.core.publisher.BaseSubscriber;
import org.reactivestreams.Subscription;

public class BaseSubscriberDemo {
    public static void main(String[] args) {
        Flux<Integer> flux = Flux.range(1, 5);

        flux.subscribe(new BaseSubscriber<>() {
            @Override
            protected void hookOnSubscribe(Subscription subscription) {
                System.out.println("Hook: Subscribed");
                request(1); // request the first item
            }

            @Override
            protected void hookOnNext(Integer value) {
                System.out.println("Hook: Received " + value);
                request(1); // request next item one by one
            }

            @Override
            protected void hookOnComplete() {
                System.out.println("Hook: Completed");
            }

            @Override
            protected void hookOnError(Throwable throwable) {
                System.err.println("Hook: Error: " + throwable.getMessage());
            }
        });
    }
}

