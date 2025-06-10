package com.nareshnepal.essentials.projectreactor;

import org.reactivestreams.*;

public class CustomReactiveExample {

    public static void main(String[] args) {
        Publisher<Integer> publisher = new MyPublisher();
        Subscriber<Integer> subscriber = new MySubscriber();

        publisher.subscribe(subscriber);
    }

    static class MyPublisher implements Publisher<Integer> {
        @Override
        public void subscribe(Subscriber<? super Integer> s) {
            MySubscription subscription = new MySubscription(s);
            s.onSubscribe(subscription);
        }

        static class MySubscription implements Subscription {
            private final Subscriber<? super Integer> subscriber;
            private int count = 0;
            private boolean completed = false;

            MySubscription(Subscriber<? super Integer> subscriber) {
                this.subscriber = subscriber;
            }

            @Override
            public void request(long n) {
                for (int i = 0; i < n && count < 5 && !completed; i++) {
                    subscriber.onNext(count++);
                }

                if (count >= 5 && !completed) {
                    completed = true;
                    subscriber.onComplete();
                }
            }

            @Override
            public void cancel() {
                System.out.println("Subscription cancelled.");
                completed = true;
            }
        }
    }

    static class MySubscriber implements Subscriber<Integer> {
        private Subscription subscription;

        @Override
        public void onSubscribe(Subscription s) {
            this.subscription = s;
            System.out.println("Subscribed!");
            subscription.request(1); // ask for 1 item
        }

        @Override
        public void onNext(Integer item) {
            System.out.println("Received: " + item);
            subscription.request(1); // ask for next item
        }

        @Override
        public void onError(Throwable t) {
            System.err.println("Error: " + t.getMessage());
        }

        @Override
        public void onComplete() {
            System.out.println("All items received.");
        }
    }
}
