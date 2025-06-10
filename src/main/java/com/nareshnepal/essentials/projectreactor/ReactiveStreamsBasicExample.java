package com.nareshnepal.essentials.projectreactor;

import org.reactivestreams.*;
import reactor.core.publisher.Flux;

public class ReactiveStreamsBasicExample {
    public static void main(String[] args) {
        Flux<Integer> flux = Flux.range(1, 5); // Publisher

        flux.subscribe(new Subscriber<>() {
            private Subscription subscription;

            @Override
            public void onSubscribe(Subscription s) {
                this.subscription = s;
                System.out.println("Subscribed");
                subscription.request(1); // request 1 item
            }

            @Override
            public void onNext(Integer integer) {
                System.out.println("Received: " + integer);
                subscription.request(1); // request next
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error: " + t.getMessage());
            }

            @Override
            public void onComplete() {
                System.out.println("Completed");
            }
        });
    }
}
