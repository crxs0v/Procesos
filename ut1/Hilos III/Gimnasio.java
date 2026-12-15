class SalaEntrenamiento
{
    private int genteEnLaSala=0;
    private final int AFORO_MAX=5;
    
    SalaEntrenamiento(){
        
    }
    
    synchronized void entrarSala(int numCliente)throws InterruptedException {
        
         while(genteEnLaSala==AFORO_MAX){
           wait();
        }
        genteEnLaSala++;
        System.out.println("Cliente "+(numCliente+1)+" entra a la sala de entrenamiento.");
    }
    synchronized void salirSala(int numCliente)throws InterruptedException{
        genteEnLaSala--;
        notifyAll();
        System.out.println("Cliente "+(numCliente+1)+" sale de la sala");
    }
    
    
}



class HiloCliente extends Thread{
    private int numCliente;
    private SalaEntrenamiento salaEntrenamiento;
    
    HiloCliente(int numCliente, SalaEntrenamiento salaEntrenamiento){
        this.numCliente=numCliente;
        this.salaEntrenamiento=salaEntrenamiento;
    }
    
    public void run(){
        try {
            
            salaEntrenamiento.entrarSala(numCliente);
            Thread.sleep(5000);
            salaEntrenamiento.salirSala(numCliente);
        }  catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
}

public class Gimnasio{
    public static void main (String[] args) throws InterruptedException{
        SalaEntrenamiento salaEntrenamiento=new SalaEntrenamiento();
        HiloCliente[]clientes=new HiloCliente[20];
        for(int i=0;i<clientes.length;i++){
            clientes[i]=new HiloCliente(i,salaEntrenamiento);   
            clientes[i].start();
        }
        
    }
}
