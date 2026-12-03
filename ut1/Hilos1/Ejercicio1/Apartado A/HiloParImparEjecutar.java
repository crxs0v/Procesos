public class HiloParImparEjecutar{
	public static void main(String[] args) throws InterruptedException {
		
		HiloParImpar a = new HiloParImpar(1);
		HiloParImpar b = new HiloParImpar(2);

		Thread hilo1 = new Thread(a);
        Thread hilo2 = new Thread(b);
    //primero impares    
	  hilo2.start();
		hilo2.join();
		hilo1.start();
		
	}
}
