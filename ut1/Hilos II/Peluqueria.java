class Peluquería{
   
    private boolean[]sillasLibres;
    private final int AFORO_MAX=6;
    private int cola=0;
    

    
    Peluquería(int numSillas) {
        sillasLibres = new boolean[numSillas];
        for (int i = 0; i < numCajas; i++) {
            sillasLibres[i] = true; 
        }
    }
    
    synchronized boolean entrarLocal(String nombreCliente){
        if((cola+numSillass.length)==AFORO_MAX){
            System.out.println("Cliente "+nombreCliente+" ve el local lleno y se va." );
        }
    }
    
    synchronized int entrarSilla(String nombreCliente)throws InterruptedException {
    
       while(true|| (cola+numSillass.length)==AFORO_MAX){
        for(int i=0; i<numSillass.length;i++){
            if(numSillass[i]){
                numSillass[i]=false;
                System.out.println("Caja "+i+" atendiendo a "+nombreCliente );
                cola++;
                return i;
            }
        }
        wait();
       }
    }
    synchronized void salirSilla(int numSilla, String nombreCliente){
        salirSilla[numSilla]=true;
        cola--;
        notifyAll(); 
    }
}


class HiloCliente extends Thread {

    private String nombreCliente;
    private Peluquería  peluquería;
    
    public HiloCliente(String nombreCliente,Peluquería peluquería){
    
        this.nombreCliente=nombreCliente;
        this.peluquería=peluquería;
    }
    

    @Override
    public void run() {
        try{
            int sillaAsignada=peluquería.entrarSilla(nombreCliente);
            Thread.sleep(2000);
            peluquería.salirSilla(sillaAsignada,nombreCliente);
        }catch(InterruptedException e){
            e.printStackTrace();
        }
        
        
    }
}


public class PeluqueríaApp {
    public static void main(String[] args) throws InterruptedException{
        Peluquería peluquería = new Peluquería(2);
        HiloCliente[] clientes = new HiloCliente[15];

        for (int i = 0; i < 15; i++) {
            clientes[i] = new HiloCliente("cliente " + (i + 1),peluquería);
            clientes[i].start();
            Thread.sleep(300);
        }

        for (int i = 0; i < 15; i++) {
            clientes[i].join();
        }

        
    
    }
}
