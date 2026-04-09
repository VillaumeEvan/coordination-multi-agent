import agents.AgentAcheteur;
import agents.AgentFournisseur;
import model.ContraintesAcheteur;
import model.ContraintesFournisseur;
import model.PreferencesAcheteur;
import negociation.StrategieAcheteur;
import negociation.StrategieFournisseur;
import model.Service;

import java.util.Date;

public class Main {
    public static void main(String[] args) {
        System.out.println("--- DÉBUT DE LA NÉGOCIATION ---");

        // Création du service avec sa compagnie
        Service billetAvion1 = new Service("Paris", "New York", "2023-12-25", "Ryanair", 850.0);
        Service billetAvion2 = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        // --- Configuration du Fournisseur ---
        ContraintesFournisseur contraintesF = new ContraintesFournisseur(0.8);
        StrategieFournisseur strategieF = new StrategieFournisseur(1.5, 6, 0.05);
        AgentFournisseur kayakAgent = new AgentFournisseur("Fournisseur_KAYAK", contraintesF, strategieF);

        // --- Configuration de l'Acheteur ---
        ContraintesAcheteur contraintesA = new ContraintesAcheteur(1.2, 6);
        PreferencesAcheteur prefsA = new PreferencesAcheteur();
        prefsA.setCompagniePreferee("Air France");
        prefsA.setCompagnieEvitee("Ryanair"); // L'acheteur déteste Ryanair
        StrategieAcheteur strategieA = new StrategieAcheteur(0.6, 6, 0.15);
        AgentAcheteur alice = new AgentAcheteur("Acheteur_Alice", contraintesA, prefsA, strategieA);

        kayakAgent.start();
        alice.start();

        // Le fournisseur initie la négociation
        kayakAgent.envoyerOffreInitiale(alice, billetAvion2);
        kayakAgent.envoyerOffreInitiale(alice, billetAvion1);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("--- FIN DE LA SIMULATION ---");
        System.exit(0);
    }
}