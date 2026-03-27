package LesThreads;

public class TestTread {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("debut programme principale traitement");
        Traitement ta = new Traitement("A");
        Traitement tb = new Traitement("B");
        ta.start(); //creer une pile :start crée une pile et  appelle la méthode run
        tb.start();
        ta.join();
        System.out.println("fin du programme");


    }
}
