class Parking{
   
    private boolean[]plazasLibres;

    
    Parking(int numPlazas) {
        plazasLibres = new boolean[numPlazas];
        for (int i = 0; i < numPlazas; i++) {
            plazasLibres[i] = true; 
        }
    }
    
    synchronized int ocuparPlaza(int numCoche)throws InterruptedException {
       while(true){
        for(int i=0; i<plazasLibres.length;i++){
            if(plazasLibres[i]){
                plazasLibres[i]=false;
                System.out.println("Plaza "+(i+1)+" ha sido ocupada por coche "+(numCoche+1) );
                return i;
            }
        }
        wait();
       }
    }
    synchronized void salirParking(int numPlaza, int numCoche){
        plazasLibres[numPlaza]=true;
        System.out.println("Plaza "+(numPlaza+1)+" ha sido liberada. Se ha ido el coche "+(numCoche+1) );
        notifyAll(); 
    }
}


class HiloCoche extends Thread {

   private int numCoche;
    
    private Parking  parking;
    
     HiloCoche(int numCoche,Parking parking){
    
        this.numCoche=numCoche;
        this.parking=parking;
    }
    

    @Override
    public void run() {
        try{
            int plazaAsignada=parking.ocuparPlaza(numCoche);
            Thread.sleep((int)(Math.random() * 3001) + 1000);
            parking.salirParking(plazaAsignada,numCoche);
         
        }catch(InterruptedException e){
            e.printStackTrace();
        }
        
        
    }
}


public class ParkingApp  {
    public static void main(String[] args) throws InterruptedException{
        Parking p = new Parking(5);
        HiloCoche[] coches = new HiloCoche[14];

        for (int i = 0; i < coches.length; i++) {
            coches[i] = new HiloCoche(i, p);
            coches[i].start();
        }

        for (int i = 0; i < coches.length; i++) {
            coches[i].join();
        }

        System.out.println("Parking cerrado.");
    
    }
}
