class CuentaBancaria {
   
    int saldo = 1000;

    synchronized void sacarDinero(String nombre, int importe) {
        if (saldo >= importe) {
            saldo = saldo - importe;
            System.out.println(nombre + " sacó de la cuenta " + importe + "€");
        } else {
            System.out.println(nombre + " no puede sacar " + importe + "€ -> NO HAY SALDO SUFICIENTE");
        }
        System.out.println("Saldo actual cuenta= " + saldo + "€");

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    synchronized void ingresarDinero(String nombre, int importe) {
        saldo = saldo + importe;
        System.out.println(nombre + " ingresó en la cuenta " + importe + "€");
        System.out.println("Saldo actual cuenta= " + saldo + "€");
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}


class HiloSacarDinero extends Thread {
    private CuentaBancaria cuenta;
    private String nombre;
    private int cantidad;

    HiloSacarDinero(CuentaBancaria micuenta, String nombre, int cantidad) {
        this.cuenta = micuenta;
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    @Override
    public void run() {
        cuenta.sacarDinero(nombre, cantidad);
    }
}

class HiloIngresarDinero extends Thread {
    private CuentaBancaria cuenta;
    private String nombre;
    private int cantidad;

    HiloIngresarDinero(CuentaBancaria micuenta, String nombre, int cantidad) {
        this.cuenta = micuenta;
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    @Override
    public void run() {
        cuenta.ingresarDinero(nombre, cantidad);
    }
}


public class HiloCajeroAutomatico {
    public static void main(String[] args) {
        
        CuentaBancaria cuenta = new CuentaBancaria();

        HiloIngresarDinero padre = new HiloIngresarDinero(cuenta, "Padre", 200);
        HiloSacarDinero madre = new HiloSacarDinero(cuenta, "Madre", 800);
        HiloIngresarDinero hijo1 = new HiloIngresarDinero(cuenta, "Hijo1", 300);
        HiloSacarDinero hijo2 = new HiloSacarDinero(cuenta, "Hijo2", 800);
        HiloSacarDinero abuelo = new HiloSacarDinero(cuenta, "Abuelo", 600);
        
        padre.start();
        madre.start();
        hijo1.start();
        hijo2.start();
        abuelo.start();
    }
}
