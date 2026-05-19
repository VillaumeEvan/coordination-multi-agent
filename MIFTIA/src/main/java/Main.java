import agents.AgentAcheteur;
import agents.AgentCoalition; // La classe représentant la coalition en tant qu'agent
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


        System.out.println("=== ÉTAPE 1 : FORMATION DES COALITIONS (PARTIE 2.A) ===");
        // On génère la structure de coalitions avant de lancer la simulation de marché
        List<Coalition> coalitionsCompetitives = AlgorithmeCouplage.formerCouplagesCompetitifs(tousLesAcheteurs);


        System.out.println("\n=== ÉTAPE 2 : CRÉATION ET LANCEMENT DES AGENTS COALITIONS ===");
        List<AgentCoalition> tousLesAgentsCoalitions = new ArrayList<>();
        int indexCoalition = 1;

        for (Coalition c : coalitionsCompetitives) {
            System.out.println("Transformation de la coalition " + c + " (Valeur: " + c.calculerValeur() + ") en Agent.");

            // On crée l'agent complet représentant le groupe
            AgentCoalition agentCo = new AgentCoalition("AgentCoalition_" + indexCoalition, c);
            tousLesAgentsCoalitions.add(agentCo);

            // On démarre uniquement le thread de la coalition (les individus ne tournent plus en tâche de fond)
            agentCo.start();
            indexCoalition++;
        }


        System.out.println("\n=== ÉTAPE 3 : SIMULATION DE LA NÉGOCIATION DE GROUPE ===");

        Service billetAvion1 = new Service("Paris", "New York", "2023-12-25", "Ryanair", 850.0);
        Service billetAvion2 = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        ContraintesFournisseur contraintesF = new ContraintesFournisseur(0.8);
        StrategieFournisseur strategieF = new StrategieFournisseur(1.5, 6, 0.05);
        AgentFournisseur kayakAgent = new AgentFournisseur("Fournisseur_KAYAK", contraintesF, strategieF);

        // Démarrage du thread du vendeur
        kayakAgent.start();

        // Le fournisseur envoie désormais ses offres initiales aux coalitions
        // Grâce au polymorphisme (AgentCoalition héritant d'AgentAcheteur), envoyerOffreInitiale reste compatible
        for (AgentCoalition agentCo : tousLesAgentsCoalitions) {
            // Exemple : On propose le vol Air France aux groupes formés
            kayakAgent.envoyerOffreInitiale(agentCo, billetAvion2);
        }

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("--- FIN DE LA SIMULATION ---");


        System.out.println("\n=== ÉTAPE COMPLÉMENTAIRE : ANALYSE DES REGROUPEMENTS GLOBAUX (IDP) ===");
        // L'algorithme IDP peut toujours être lancé ici pour comparer la structure globale idéale
        AlgorithmeIDP.executerIDP(tousLesAcheteurs);

        System.exit(0);
    }
}