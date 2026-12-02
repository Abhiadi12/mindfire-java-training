
public class Lesson02 {
    public static void main(String[] args) {
        MonitorLockExample obj = new MonitorLockExample();
        Thread t1 = new Thread(() -> obj.task1());
        Thread t2 = new Thread(() -> obj.task2());
        Thread t3 = new Thread(() -> obj.task3());
        t1.start();
        t2.start();
        t3.start();
    }
}

class MonitorLockExample {
    public synchronized void task1() { // needs obj's lock for the whole method
        try {
            System.out.println("inside task1");
            Thread.sleep(10000); // sleeps 10 s and still HOLDS the lock
            System.out.println("task1, after sleep");
        } catch (Exception e) {
        }
    }

    public void task2() {
        System.out.println("task2, but before synchronized"); // no lock needed
        synchronized (this) { // needs obj's lock, so it waits for task1
            System.out.println("task2, inside synchronized");
        }
    }

    public void task3() {
        System.out.println("task3"); // no lock, runs right away
    }
}
