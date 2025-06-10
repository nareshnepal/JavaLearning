package com.nareshnepal.essentials.projectreactor;

import reactor.core.publisher.Flux;

public class LambdaSubscriberDemo {

    public static void main(String[] args) {

        Flux<Integer> numberFlux = Flux.range(1, 5);

        numberFlux.subscribe(
                value -> {
                    System.out.println("[onNext] Received: " + value);
                },
                error -> {
                    System.err.println("[onError] Error: " + error);
                },
                () -> {
                    System.out.println("[onComplete] Stream completed");
                },
                subscription -> {
                    System.out.println("[onSubscribe] Subscribed!");
                    subscription.request(2); // request only 2 items initially
                }
        );
    }
}
