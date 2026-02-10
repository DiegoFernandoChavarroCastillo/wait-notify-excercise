package edu.eci.arsw.primefinder;

import java.util.LinkedList;
import java.util.List;

public class PrimeFinderThread extends Thread {

    int a, b;
    private final PauseController pauseController;

    private List<Integer> primes;

    public PrimeFinderThread(int a, int b, PauseController pauseController) {
        super();
        this.primes = new LinkedList<>();
        this.a = a;
        this.b = b;
        this.pauseController = pauseController;
    }

    @Override
    public void run() {
        for (int i = a; i < b; i++) {
            if (isPrime(i)) {
                System.out.println(i);
                System.out.flush();
                primes.add(i);

            }

            if (i % 10000 == 0) {
                // Verificar pausa periódicamente para no sacrificar rendimiento
                try {
                    pauseController.checkandWait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        // Informar que el hilo terminó para no bloquear el Control
        pauseController.threadFinished();

    }

    boolean isPrime(int n) {
        boolean ans;
        if (n > 2) {
            ans = n % 2 != 0;
            for (int i = 3; ans && i * i <= n; i += 2) {
                ans = n % i != 0;
            }
        } else {
            ans = n == 2;
        }
        return ans;
    }

    public List<Integer> getPrimes() {
        return primes;
    }

    public void checkPause() throws InterruptedException {
        synchronized (pauseController) {
            while (pauseController.isPaused()) {
                pauseController.wait();
            }
        }
    }

}
