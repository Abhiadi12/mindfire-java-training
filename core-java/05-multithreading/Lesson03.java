class SharedResource {
    boolean itemAvailable = false;

    public synchronized void addItem() {
        itemAvailable = true;
        System.out.println("Item added by: " + Thread.currentThread().getName()
                + " and invoking all threads which are waiting");
        notifyAll(); // wake every thread waiting on THIS object
    }

    public synchronized void consumeItem() {
        System.out.println("ConsumeItem method invoked by: " + Thread.currentThread().getName());
        while (!itemAvailable) { // while, not if: re-check after every wake-up
            try {
                System.out.println("Thread " + Thread.currentThread().getName() + " is waiting now");
                wait(); // RELEASES the lock and sleeps until notified
            } catch (Exception e) {
            }
        }
        System.out.println("Item Consumed by: " + Thread.currentThread().getName());
        itemAvailable = false;
    }
}

public class Lesson03 {
    public static void main(String[] args) {
        SharedResource sharedResource = new SharedResource();
        Thread producerThread = new Thread(() -> sharedResource.addItem());
        Thread consumerThread1 = new Thread(() -> sharedResource.consumeItem());
        Thread consumerThread2 = new Thread(() -> sharedResource.consumeItem());

        consumerThread1.start();
        consumerThread2.start();
        producerThread.start();
    }
}
