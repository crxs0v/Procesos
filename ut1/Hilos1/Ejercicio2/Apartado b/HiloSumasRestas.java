public class HiloSumasRestas implements Runnable {
 
    private static int numero = 1000;
    
    private int numveces;
    private String operacion;

    public HiloSumasRestas(int numveces, String operacion) {
        this.numveces = numveces;
        this.operacion = operacion;
    }

    public int incrementar(int numveces) {
        synchronized (HiloSumasRestas.class){
        for (int i = 0; i < numveces; i++) {
            numero++;
        }
        return numero;}
    }

    public int decrementar(int numveces) {
        synchronized (HiloSumasRestas.class){
        for (int i = 0; i < numveces; i++) {
            numero--;
        }
        return numero;}
    }

    @Override
    public void run() {
        String nombre = Thread.currentThread().getName();
        
        if (operacion.equals("+")) {
            int resultado = incrementar(numveces);
            System.out.println(nombre + " suma " + numveces + ". Resultado = " + resultado);
        } else if (operacion.equals("-")) {
            int resultado = decrementar(numveces);
            System.out.println(nombre + " resta " + numveces + " . Resultado = " + resultado);
        }
    }
}
