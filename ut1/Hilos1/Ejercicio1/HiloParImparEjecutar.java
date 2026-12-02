public class HiloParImparEjecutar{
	public static void main(String[] args) {
		
		HiloParImpar a = new HiloParImpar(1);
		HiloParImpar b = new HiloParImpar(2);

		Thread hilo1 = new Thread(a);
        Thread hilo2 = new Thread(b);
	
		hilo1.start();		
		hilo2.start();
		
	}
}
