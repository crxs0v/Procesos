public class HiloParImpar implements Runnable{
	private int tipo;

	public HiloParImpar(int tipo){
		this.tipo=tipo;
	}


	public void run(){

		String nombreHilo = Thread.currentThread().getName();

		if(tipo==1){
			
			for (int i=1; i<101;i++){
				if (i%2==0){
				System.out.println("HILO " + nombreHilo + " generando número par " + i);
				System.out.println();
				}
			}
		}else if(tipo==2){
			
			for(int i=101;i<201;i++){
				if (i%2!=0){
			System.out.println("HILO " + nombreHilo + " generando número impar " + i);
				}
			}
		}
	}
	
}
