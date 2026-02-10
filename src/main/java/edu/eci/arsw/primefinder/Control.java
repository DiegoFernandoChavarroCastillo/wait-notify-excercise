/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.primefinder;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 *
 */
public class Control extends Thread {

    private final static int NTHREADS = 3;
    private final static int MAXVALUE = 30000000;
    private final static int TMILISECONDS = 5000;
    int primos = 0;

    private final int NDATA = MAXVALUE / NTHREADS;

    private final PauseController pauseController;
    private PrimeFinderThread pft[];

    private Control(PauseController pauseController) {
        super();
        this.pft = new PrimeFinderThread[NTHREADS];
        this.pauseController = pauseController;

        int i;
        for (i = 0; i < NTHREADS - 1; i++) {
            PrimeFinderThread elem = new PrimeFinderThread(i * NDATA, (i + 1) * NDATA, pauseController);
            pft[i] = elem;
        }
        pft[i] = new PrimeFinderThread(i * NDATA, MAXVALUE + 1, pauseController);
    }

    public static Control newControl(PauseController pauseController) {
        pauseController.setTotalThreads(NTHREADS);
        return new Control(pauseController);
    }

    private int contrarPrimos() {
        int total = 0;
        for (int i = 0; i < NTHREADS; i++) {
            total += pft[i].getPrimes().size();
        }
        return total;
    }

    @Override
    public void run() {
        Scanner sc = new Scanner(System.in); 
    
        for (int i = 0; i < NTHREADS; i++) {
            pft[i].start();
        }

        while (true) {
            try {
                Thread.sleep(TMILISECONDS);
                pauseController.pauseAll();
                pauseController.waitforAllPaused();

                int total = contrarPrimos();
                System.out.println("Primos encontrados: " + total);
                System.out.flush();
                sc.nextLine(); 
                pauseController.resumeAll();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

}
