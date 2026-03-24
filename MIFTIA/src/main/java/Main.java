import agents.AgentAcheteur;
import agents.AgentFournisseur;
import communication.Message;
import model.ContraintesAcheteur;
import model.ContraintesFournisseur;
import negociation.StrategieAcheteur;
import model.Offre;
import model.Service;

public class Main {
    public static void main(String[] args) {
        System.out.println("--- DÉBUT DE LA NÉGOCIATION ---");

        Service billetTrain = new Service("Lyon", "Paris", "2023-12-25");

        ContraintesFournisseur contraintesF = new ContraintesFournisseur(50.0);
        AgentFournisseur sncf = new AgentFournisseur("Fournisseur_SNCF", contraintesF);

        ContraintesAcheteur contraintesA = new ContraintesAcheteur(800.0, 6);
        StrategieAcheteur strategieA = new StrategieAcheteur(400.0, 5, 15.0);
        AgentAcheteur alice = new AgentAcheteur("Acheteur_Alice", contraintesA, strategieA);

        alice.ajouterFournisseur(sncf);

        sncf.start();
        alice.start();

        System.out.println("Le fournisseur publie sa première offre...");

        Offre premiereOffre = new Offre(800.0, billetTrain, sncf.getIda());
        Message messageInitial = new Message(sncf, premiereOffre);

        alice.recevoirMessage(messageInitial);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("--- FIN DE LA SIMULATION ---");
        System.exit(0);
    }
}