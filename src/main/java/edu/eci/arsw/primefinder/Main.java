package edu.eci.arsw.primefinder;

public class Main {

    public static void main(String[] args) {
        
        PauseController pauseController = new PauseController();
        Control control = Control.newControl(pauseController);
        
        
        control.start();

    }
	
}
