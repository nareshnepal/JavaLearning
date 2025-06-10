package com.nareshnepal.essentials.projectreactor;

import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;
import reactor.core.publisher.Flux;

public class ReactiveStreamsBackPressureDemo {

    public static void main(String[] args) {

        Flux<Integer> flux = Flux.range(1, 10);

        flux.subscribe(new Subscriber<>() {
            private Subscription subscription;
            private int count = 0;
            private final int requestSize = 2;

            @Override
            public void onSubscribe(Subscription s) {
                this.subscription = s;
                System.out.println("Subscribed and requesting " + requestSize + " items");
                subscription.request(requestSize); // Request 2 items initially
            }

            @Override
            public void onNext(Integer integer) {
                System.out.println("Received: " + integer);
                count++;

                // When 2 items are received, request 2 more
                if (count % requestSize == 0) {
                    System.out.println("Requesting next " + requestSize + " items");
                    subscription.request(requestSize);
                }
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error occurred: " + t.getMessage());
            }

            @Override
            public void onComplete() {
                System.out.println("Completed");
            }
        });
    }
}
