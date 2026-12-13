class SalaEntrenamiento{
 private boolean[] aforo;

 SalaEntrenamiento(){
    aforo = new boolean[5];
        for (int i = 0; i < 5; i++) {
            aforo[i] = true; 
        }
 }
 
 synchronized  int ocuparAforo(String nombreCliente, boolean haEntrado)throws InterruptedException {
       while(true){
        for(int i=0; i<aforo.length;i++){
            if(aforo[i] &&!haEntrado){
                aforo[i]=false;
                System.out.println("Bienvenido a la sala de entreno "+nombreCliente );
                haEntrado=true;
                return i;
            }
           
        }
       
     
        wait();
       }
    }
    synchronized void salir(String nombreCliente,int plaza){
        
        aforo[plaza]=true;
        notifyAll(); 
    }



}
class HiloCliente extends Thread{
    private String nombreCliente;
    private boolean haEntrado=false;
    private SalaEntrenamiento salaEntrenamiento;

    HiloCliente(String nombreCliente, SalaEntrenamiento salaEntrenamiento){
        this.nombreCliente=nombreCliente;
        this.salaEntrenamiento=salaEntrenamiento;
        
    }
    public void run() {
        try{
            int numPlaza=salaEntrenamiento.ocuparAforo(nombreCliente,haEntrado);
            Thread.sleep(5000);
            salaEntrenamiento.salir(nombreCliente,numPlaza);
            haEntrado=true;
        }catch(InterruptedException e){
            e.printStackTrace();
        }
        
        
    }



}
public class Gimnasio{
    public static void main(String[] args) throws InterruptedException{
        HiloCliente[] clientes = new HiloCliente[20];
        SalaEntrenamiento s1=new SalaEntrenamiento();

        for (int i = 0; i < clientes.length; i++) {
            clientes[i] = new HiloCliente("cliente " + (i + 1),s1);
            clientes[i].start();
        }
         for (int i = 0; i < clientes.length; i++) {
            clientes[i].join();
        }
        System.out.println("Gimnasio cerrado, nos vemos mañana");
    }
}
