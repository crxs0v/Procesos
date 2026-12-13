class Caja{
   
    private boolean[]cajasLibres;

    
    Caja(int numCajas) {
        cajasLibres = new boolean[numCajas];
        for (int i = 0; i < numCajas; i++) {
            cajasLibres[i] = true; 
        }
    }
    
    synchronized int ocuparCaja(String nombreCliente)throws InterruptedException {
       while(true){
        for(int i=0; i<cajasLibres.length;i++){
            if(cajasLibres[i]){
                cajasLibres[i]=false;
                System.out.println("Caja "+i+" atendiendo a "+nombreCliente );
                return i;
            }
        }
        wait();
       }
    }
    synchronized void salirCaja(int numCaja, String nombreCliente){
        cajasLibres[numCaja]=true;
        notifyAll(); 
    }
}


class HiloCliente extends Thread {

   private String nombreCliente;
    private boolean haSidoAtendido=false;
    private Caja  cajas;
    
    public HiloCliente(String nombreCliente,Caja cajas){
    
        this.nombreCliente=nombreCliente;
        this.cajas=cajas;
    }
    

    public boolean getHaSidoAtendido(){
        return haSidoAtendido;
    }
    public void setHaSidoAtendido(boolean haSidoAtendido){
        this.haSidoAtendido=haSidoAtendido;
    }
    @Override
    public void run() {
        try{
            int cajaAsignada=cajas.ocuparCaja(nombreCliente);
            Thread.sleep(5000);
            cajas.salirCaja(cajaAsignada,nombreCliente);
            haSidoAtendido=true;
        }catch(InterruptedException e){
            e.printStackTrace();
        }
        
        
    }
}


public class HiloSupermercado  {
    public static void main(String[] args) throws InterruptedException{
        Caja cajas = new Caja(3);
        HiloCliente[] clientes = new HiloCliente[15];

        for (int i = 0; i < 15; i++) {
            clientes[i] = new HiloCliente("cliente " + (i + 1), cajas);
            clientes[i].start();
        }

        for (int i = 0; i < 15; i++) {
            clientes[i].join();
        }

        System.out.println("Supermercado cerrado.");
    
    }
}
