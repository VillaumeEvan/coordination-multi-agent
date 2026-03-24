import agents.AgentAcheteur;
import agents.AgentFournisseur;
import model.ContraintesAcheteur;
import model.ContraintesFournisseur;
import model.PreferencesAcheteur;
import model.PreferencesFournisseur;
import negociation.StrategieAcheteur;
import negociation.StrategieFournisseur;
import model.Service;

import java.util.Date;

public class Main {
    public static void main(String[] args) {
        System.out.println("--- DÉBUT DE LA NÉGOCIATION ---");

        // Création du service avec sa compagnie
        Service billetAvion1 = new Service("Paris", "New York", "2023-12-25", "Ryanair");
        Service billetAvion2 = new Service("Paris", "New York", "2023-12-25", "Air France");


        // --- Configuration du Fournisseur ---
        ContraintesFournisseur contraintesF = new ContraintesFournisseur(450.0);
        PreferencesFournisseur prefsF = new PreferencesFournisseur(new Date()); // Mise en vente immédiate souhaitée
        StrategieFournisseur strategieF = new StrategieFournisseur(800.0, 6, 0.05);
        AgentFournisseur kayakAgent = new AgentFournisseur("Fournisseur_KAYAK", contraintesF, prefsF, strategieF);

        // --- Configuration de l'Acheteur ---
        ContraintesAcheteur contraintesA = new ContraintesAcheteur(600.0, 6);
        PreferencesAcheteur prefsA = new PreferencesAcheteur();
        prefsA.setCompagniePreferee("Air France");
        prefsA.setCompagnieEvitee("Ryanair"); // L'acheteur déteste Ryanair
        StrategieAcheteur strategieA = new StrategieAcheteur(400.0, 6, 0.10);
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