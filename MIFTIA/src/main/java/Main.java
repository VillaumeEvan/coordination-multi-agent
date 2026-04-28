import agents.AgentAcheteur;
import agents.AgentFournisseur;
import algorithmes.AlgorithmeCouplage;
import algorithmes.AlgorithmeIDP;
import model.Coalition;
import model.ContraintesAcheteur;
import model.ContraintesFournisseur;
import model.PreferencesAcheteur;
import negociation.StrategieAcheteur;
import negociation.StrategieFournisseur;
import model.Service;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        // --- 1. CRÉATION DES AGENTS ACHETEURS ---
        List<AgentAcheteur> tousLesAcheteurs = new ArrayList<>();

        // Acheteur 1 : Alice (Aime Air France)
        ContraintesAcheteur contraintesA = new ContraintesAcheteur(1.2, 6);
        PreferencesAcheteur prefsA = new PreferencesAcheteur();
        prefsA.setCompagniePreferee("Air France");
        prefsA.setCompagnieEvitee("Ryanair");
        AgentAcheteur alice = new AgentAcheteur("Acheteur_Alice", contraintesA, prefsA, new StrategieAcheteur(0.6, 6, 0.15));
        tousLesAcheteurs.add(alice);

        // Acheteur 2 : Bob (Aime Air France)
        PreferencesAcheteur prefsB = new PreferencesAcheteur();
        prefsB.setCompagniePreferee("Air France");
        prefsB.setCompagnieEvitee("EasyJet");
        AgentAcheteur bob = new AgentAcheteur("Acheteur_Bob", new ContraintesAcheteur(1.1, 6), prefsB, new StrategieAcheteur(0.6, 6, 0.15));
        tousLesAcheteurs.add(bob);

        // Acheteur 3 : Charlie (Aime Lufthansa)
        PreferencesAcheteur prefsC = new PreferencesAcheteur();
        prefsC.setCompagniePreferee("Lufthansa");
        prefsC.setCompagnieEvitee("Ryanair");
        AgentAcheteur charlie = new AgentAcheteur("Acheteur_Charlie", new ContraintesAcheteur(1.0, 5), prefsC, new StrategieAcheteur(0.5, 5, 0.10));
        tousLesAcheteurs.add(charlie);


        // --- 2. TESTS DES ALGORITHMES DE COALITION (Partie 2 du TP) ---
        System.out.println("=== TEST PARTIE 2.A : COUPLAGE COMPÉTITIF ===");
        List<Coalition> coalitionsCompetitives = AlgorithmeCouplage.formerCouplagesCompetitifs(tousLesAcheteurs);
        for (Coalition c : coalitionsCompetitives) {
            System.out.println("Coalition formée : " + c + " (Valeur : " + c.calculerValeur() + ")");
        }

        System.out.println("\n=== TEST PARTIE 2.B : ALGORITHME IDP ===");
        AlgorithmeIDP.executerIDP(tousLesAcheteurs);


        // --- 3. DÉMARRAGE DE LA NÉGOCIATION (Partie 1 du TP) ---
        System.out.println("\n=== DÉBUT DE LA NÉGOCIATION ===");

        Service billetAvion1 = new Service("Paris", "New York", "2023-12-25", "Ryanair", 850.0);
        Service billetAvion2 = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        ContraintesFournisseur contraintesF = new ContraintesFournisseur(0.8);
        StrategieFournisseur strategieF = new StrategieFournisseur(1.5, 6, 0.05);
        AgentFournisseur kayakAgent = new AgentFournisseur("Fournisseur_KAYAK", contraintesF, strategieF);

        // --- GESTION DE LA FIDÉLITÉ ---
        // Alice est enregistrée comme cliente régulière, elle aura de meilleurs tarifs
        kayakAgent.ajouterClientRegulier("Acheteur_Alice");

        // Démarrage des threads
        kayakAgent.start();
        alice.start();
        bob.start();
        charlie.start();

        // Le fournisseur lance les négociations
        kayakAgent.envoyerOffreInitiale(alice, billetAvion2); // Alice avec Air France (Client Fidèle)
        kayakAgent.envoyerOffreInitiale(bob, billetAvion1);   // Bob avec Ryanair (Client Normal)

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("--- FIN DE LA SIMULATION ---");
        System.exit(0);
    }
}