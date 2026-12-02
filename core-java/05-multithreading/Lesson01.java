class MultithreadingLearning implements Runnable {
    @Override
    public void run() {
        System.out.println("code executed by thread: " + Thread.currentThread().getName());
    }
}

class MultithreadingLearning2 extends Thread {
    @Override
    public void run() {
        System.out.println("code executed by thread: " + Thread.currentThread().getName());
    }
}

public class Lesson01 {
    public static void main(String[] args) {

        MultithreadingLearning runnableObj = new MultithreadingLearning();
        Thread thread = new Thread(runnableObj); // hand the task to a Thread

        MultithreadingLearning2 thread2 = new MultithreadingLearning2(); // create a thread object
        thread.start();
        thread2.start();
        System.out.println("Hello world");
    }
}

// Java does not guarantee the execution order of multiple threads. The thread
// scheduler decides which thread gets CPU time.