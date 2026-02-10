package edu.eci.arsw.primefinder;

public class PauseController {
    private boolean paused = false;
    private int threadsWaiting = 0;
    private int totalThreads;

    public synchronized boolean isPaused() {
        return paused;
    }

    public synchronized void checkandWait() throws InterruptedException {
        if (paused) {
            threadsWaiting++;
            if (threadsWaiting == totalThreads) {
                notifyAll();
            }
            while (paused) {
                wait();
            }
            threadsWaiting--;
        }
    }

    public synchronized void pauseAll() {
        paused = true;
    }

    public synchronized void resumeAll() {
        paused = false;
        notifyAll();
    }

    public synchronized void waitforAllPaused() throws InterruptedException {
        while (threadsWaiting < totalThreads) {
            wait();
        }
    }

    public synchronized void setTotalThreads(int totalThreads) {
        this.totalThreads = totalThreads;
    }

 
    public synchronized void threadFinished() {
        totalThreads--;
        if (threadsWaiting == totalThreads && totalThreads >= 0) {
            notifyAll();
        }
    }

}
