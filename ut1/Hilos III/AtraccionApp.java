class Atraccion {
    private int pasajeros = 0;
    private final int CAPACIDAD_MAX = 4;
    private boolean enViaje = false;

    synchronized void subirAtraccion(int numPersona) throws InterruptedException {
        
        while (pasajeros == CAPACIDAD_MAX || enViaje) {
            wait();
        }

        pasajeros++;
        System.out.println("Visitante " + (numPersona + 1) + " sube a la vagoneta (" + pasajeros + "/4)");

        if (pasajeros == CAPACIDAD_MAX) {
           
            enViaje = true;
            System.out.println("Vagoneta llena, ¡arranca el viaje!");
            notifyAll();
        } else {
            // Los 3 primeros esperan sentados hasta que el 4º ponga enViaje = true
            while (!enViaje) {
                wait();
            }
        }
    }

    synchronized void salirAtraccion(int numPersona) {
        pasajeros--;
        System.out.println("Visitante " + (numPersona + 1) + " baja de la vagoneta. Quedan: " + pasajeros);

        
        if (pasajeros == 0) {
            enViaje = false;
            notifyAll();
        }
    }
}

class HiloPersona extends Thread {
    private int numPersona;
    private Atraccion atraccion;

    HiloPersona(int numPersona, Atraccion atraccion) {
        this.numPersona = numPersona;
        this.atraccion = atraccion;
    }

    @Override
    public void run() {
        try {
            atraccion.subirAtraccion(numPersona);
            Thread.sleep(2000); // Los 4 viajan durante 2 segundos
            atraccion.salirAtraccion(numPersona);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class AtraccionApp {
    public static void main(String[] args) throws InterruptedException {
        Atraccion atraccion = new Atraccion();
        HiloPersona[] personas = new HiloPersona[12];

        for (int i = 0; i < personas.length; i++) {
            personas[i] = new HiloPersona(i, atraccion);
            personas[i].start();
        }

        for (int i = 0; i < personas.length; i++) {
            personas[i].join();
        }

        System.out.println("Atraccion cerrada.");
    }
}
