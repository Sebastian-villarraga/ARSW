package edu.eci.arsw.math;

public class ExecutionControl {

    private static boolean paused = false;
    private static final Object lock = new Object();

    public static void requestPause() {
        synchronized (lock) {
            paused = true;
        }
    }

    public static void resume() {
        synchronized (lock) {
            paused = false;
            lock.notifyAll();
        }
    }

    public static void waitIfPaused() {
        synchronized (lock) {
            while (paused) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}
