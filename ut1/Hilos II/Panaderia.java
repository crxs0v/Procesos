class Mostrador {
    private int barrasDisponibles = 0;
    private final int CAPACIDAD_MAX = 4;

    // Método PUT (Productor): mete una barra si hay hueco
    synchronized void ponerBarra(int numBarra) throws InterruptedException {
        if (barrasDisponibles == CAPACIDAD_MAX) {
            System.out.println("Mostrador lleno (4/4). Panadero esperando...");
        }

        while (barrasDisponibles == CAPACIDAD_MAX) {
            wait();
        }

        barrasDisponibles++;
        System.out.println("Panadero coloca la barra " + numBarra + " -> En mostrador: " + barrasDisponibles + "/" + CAPACIDAD_MAX);
        notifyAll();
    }

    // Método GET (Consumidor): compra una barra si hay disponibles
    synchronized void comprarBarra(String nombreCliente) throws InterruptedException {
        if (barrasDisponibles == 0) {
            System.out.println(nombreCliente + " llega pero no hay pan. Esperando...");
        }

        while (barrasDisponibles == 0) {
            wait();
        }

        barrasDisponibles--;
        System.out.println(nombreCliente + " compra una barra -> Quedan: " + barrasDisponibles + "/" + CAPACIDAD_MAX);
        notifyAll();
    }
}

class HiloPanadero extends Thread {
    private Mostrador mostrador;
    private int totalBarras;

    public HiloPanadero(Mostrador mostrador, int totalBarras) {
        this.mostrador = mostrador;
        this.totalBarras = totalBarras;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= totalBarras; i++) {
                Thread.sleep(1000); // Tarda 1 segundo en hornear cada barra
                mostrador.ponerBarra(i);
            }
            System.out.println("--- El panadero ha terminado de hornear las " + totalBarras + " barras ---");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

class HiloCliente extends Thread {
    private String nombreCliente;
    private Mostrador mostrador;

    public HiloCliente(String nombreCliente, Mostrador mostrador) {
        this.nombreCliente = nombreCliente;
        this.mostrador = mostrador;
    }

    @Override
    public void run() {
        try {
            // Llegada escalonada aleatoria entre 500 ms y 2000 ms
            Thread.sleep((int) (Math.random() * 1501) + 500);
            mostrador.comprarBarra(nombreCliente);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class Panaderia {
    public static void main(String[] args) throws InterruptedException {
        final int TOTAL_BARRAS_Y_CLIENTES = 10;
        Mostrador mostrador = new Mostrador();

        
        HiloPanadero panadero = new HiloPanadero(mostrador, TOTAL_BARRAS_Y_CLIENTES);
        panadero.start();

       
        HiloCliente[] clientes = new HiloCliente[TOTAL_BARRAS_Y_CLIENTES];
        for (int i = 0; i < clientes.length; i++) {
            clientes[i] = new HiloCliente("Cliente " + (i + 1), mostrador);
            clientes[i].start();
        }

       
        panadero.join();
        for (int i = 0; i < clientes.length; i++) {
            clientes[i].join();
        }

        System.out.println("Panaderia cerrada, todo vendido!");
    }
}
