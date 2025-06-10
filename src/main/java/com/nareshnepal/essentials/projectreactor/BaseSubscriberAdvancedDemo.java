package com.nareshnepal.essentials.projectreactor;

import org.reactivestreams.Subscription;
import reactor.core.publisher.Flux;
import reactor.core.publisher.BaseSubscriber;

public class BaseSubscriberAdvancedDemo {

    public static void main(String[] args) {
        Flux<Integer> numberFlux = Flux.range(1, 10)
                .map(i -> {
                    if (i == 7) throw new RuntimeException("Boom at 7!");
                    return i;
                });

        numberFlux.subscribe(new CustomSubscriber());
    }

    static class CustomSubscriber extends BaseSubscriber<Integer> {
        private int count = 0;

        @Override
        protected void hookOnSubscribe(Subscription subscription) {
            System.out.println("Subscribed. Requesting first item...");
            request(1);  // Start the data flow manually
        }

        @Override
        protected void hookOnNext(Integer value) {
            System.out.println("Received: " + value);
            count++;

            if (count >= 5) {
                System.out.println("Received enough data. Cancelling subscription...");
                cancel();  // Stop receiving more data
                return;
            }

            request(1);  // Request the next item manually
        }

        @Override
        protected void hookOnError(Throwable throwable) {
            System.out.println("Error occurred: " + throwable.getMessage());
        }

        @Override
        protected void hookOnComplete() {
            System.out.println("Stream completed successfully.");
        }

        @Override
        protected void hookOnCancel() {
            System.out.println("Subscription cancelled by subscriber.");
        }
    }
}

