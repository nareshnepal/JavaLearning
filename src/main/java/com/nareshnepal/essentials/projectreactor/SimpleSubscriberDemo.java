package com.nareshnepal.essentials.projectreactor;

import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;
import reactor.core.publisher.Flux;

public class SimpleSubscriberDemo {
    public static void main(String[] args) {
        Flux<Integer> flux = Flux.range(1, 5);

        flux.subscribe(new Subscriber<>() {
            private Subscription subscription;

            @Override
            public void onSubscribe(Subscription s) {
                this.subscription = s;
                System.out.println("Subscribed");
                subscription.request(1); // request one item
            }

            @Override
            public void onNext(Integer integer) {
                System.out.println("Received: " + integer);
                subscription.request(1); // request next item
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error: " + t.getMessage());
            }

            @Override
            public void onComplete() {
                System.out.println("Completed");
            }
        });
    }
}
