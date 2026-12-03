public class HiloSumasRestasEjecutar {
    public static void main(String[] args)throws InterruptedException {
        HiloSumasRestas t1 = new HiloSumasRestas(100, "+");
        HiloSumasRestas t2 = new HiloSumasRestas(100, "-");
        HiloSumasRestas t3 = new HiloSumasRestas(1, "+");
        HiloSumasRestas t4 = new HiloSumasRestas(1, "-");
        Thread h1 = new Thread(t1, "HiloSuma1");
        Thread h2 = new Thread(t2, "HiloResta2");
        Thread h3 = new Thread(t3, "HiloSuma3");
        Thread h4 = new Thread(t4, "HiloResta4");
       
        h3.start();
        h3.join();
        h4.start();
        h4.join();
        h2.start();
        h2.join();
       
        
    }
}
