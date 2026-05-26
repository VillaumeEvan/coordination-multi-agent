import agents.AgentAcheteur;
import agents.AgentCoalition;
import agents.AgentFournisseur;
import algorithmes.AlgorithmeCouplage;
import algorithmes.AlgorithmeIDP;
import algorithmes.AlgorithmeIP;
import algorithmes.AlgorithmeHybride;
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

    /** Construit la liste des acheteurs individuels. */
    private static List<AgentAcheteur> creerAcheteurs() {
        List<AgentAcheteur> acheteurs = new ArrayList<>();

        PreferencesAcheteur prefsAlice = new PreferencesAcheteur();
        prefsAlice.setCompagniePreferee("Air France");
        prefsAlice.setCompagnieEvitee("Ryanair");
        acheteurs.add(new AgentAcheteur("Alice", new ContraintesAcheteur(1.05, 6), prefsAlice, new StrategieAcheteur(0.85, 6, 0.04)));

        // Bob — préfère Air France, évite EasyJet, budget ×1.3, max 6 tours
        PreferencesAcheteur prefsBob = new PreferencesAcheteur();
        prefsBob.setCompagniePreferee("Air France");
        prefsBob.setCompagnieEvitee("EasyJet");
        acheteurs.add(new AgentAcheteur("Bob", new ContraintesAcheteur(1.10, 6), prefsBob, new StrategieAcheteur(0.90, 6, 0.03)));

        // Charlie — préfère Lufthansa, évite Ryanair, budget ×1.5, max 5 tours
        PreferencesAcheteur prefsCharlie = new PreferencesAcheteur();
        prefsCharlie.setCompagniePreferee("Lufthansa");
        prefsCharlie.setCompagnieEvitee("Ryanair");
        acheteurs.add(new AgentAcheteur("Charlie", new ContraintesAcheteur(1.00, 5), prefsCharlie, new StrategieAcheteur(0.80, 5, 0.05)));

        return acheteurs;
    }

    /** Crée le fournisseur KAYAK (plancher 90 %, départ ×1.15, max 6 tours, baisse 4 %/tour). */
    private static AgentFournisseur creerFournisseur() {
        AgentFournisseur fournisseur = new AgentFournisseur("Fournisseur_KAYAK", new ContraintesFournisseur(0.90), new StrategieFournisseur(1.15, 6, 0.04));
        fournisseur.ajouterClientRegulier("Charlie");
        return fournisseur;
    }

    private static void question1() throws InterruptedException {
        System.out.println("\n=====  QUESTION 1 — Modélisation et négociation individuelle  =====");

        Service billet = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);
        List<AgentAcheteur> acheteurs = creerAcheteurs();

        for (AgentAcheteur a : acheteurs) a.start();

        for (AgentAcheteur a : acheteurs) {
            System.out.println("\n--- Négociation avec " + a.getIda() + " ---");

            AgentFournisseur fournisseur = creerFournisseur();
            fournisseur.start();

            fournisseur.envoyerOffreInitiale(a, billet);
            Thread.sleep(600);

            fournisseur.interrupt();
        }

        Thread.sleep(1000);
        for (AgentAcheteur a : acheteurs) a.interrupt();

        System.out.println("\n=====  [FIN Q1] Négociations individuelles terminées.  =====");
    }

    private static void question2a() throws InterruptedException {
        System.out.println("\n=====  QUESTION 2A — Coalitions compétitives (Algorithme Couplage)  =====");

        List<AgentAcheteur> acheteurs = creerAcheteurs();

        System.out.println(">> Formation des coalitions :");
        List<Coalition> coalitions = AlgorithmeCouplage.formerGroupesCompatibles(acheteurs);

        System.out.println("\n>> Résumé des coalitions formées :");
        for (Coalition c : coalitions) {
            System.out.println("Coalition " + c + " — valeur : " + c.calculerValeur());
        }

        System.out.println("\n>> Lancement des négociations de groupe :");
        Service billet = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        List<AgentCoalition> agentsCoalitions = new ArrayList<>();
        int idx = 1;
        for (Coalition c : coalitions) {
            AgentCoalition ac = new AgentCoalition("Coalition_" + idx++, c);
            agentsCoalitions.add(ac);
            ac.start();
        }

        // Boucle de négociation
        for (AgentCoalition ac : agentsCoalitions) {
            System.out.println("\n--- Négociation avec " + ac.getIda() + " (" + ac.getCoalition().getMembres().size() + " membres) ---");

            AgentFournisseur fournisseur = creerFournisseur();
            fournisseur.start();

            fournisseur.envoyerOffreInitiale(ac, billet);
            Thread.sleep(600);

            fournisseur.interrupt();
        }

        Thread.sleep(1000);
        for (AgentCoalition ac : agentsCoalitions) ac.interrupt();

        System.out.println("\n=====  [FIN Q2A] Négociations de groupe (couplage) terminées. =====");
    }

    private static void question2bIDP() throws InterruptedException {
        System.out.println("\n=====  QUESTION 2B IDP — Coalitions coopératives optimales  =====");

        List<AgentAcheteur> acheteurs = creerAcheteurs();

        List<Coalition> meilleuresCoalitions = AlgorithmeIDP.executerIDP(acheteurs);

        System.out.println("\n----- COALITIONS OPTIMALES TROUVÉES PAR IDP -----");
        for (Coalition c : meilleuresCoalitions) {
            System.out.println("  * " + c + " (valeur : " + c.calculerValeur() + ")");
        }

        List<AgentCoalition> agentsCoalitions = new ArrayList<>();
        int idx = 1;
        for (Coalition c : meilleuresCoalitions) {
            AgentCoalition ac = new AgentCoalition("IDP_Coalition_" + idx++, c);
            agentsCoalitions.add(ac);
            ac.start();
        }

        System.out.println("\n----- NÉGOCIATION FINALE AVEC LES COALITIONS OPTIMALES (IDP) -----");



        Service billet = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        for (AgentCoalition ac : agentsCoalitions) {
            System.out.println("\n--- Négociation avec " + ac.getIda() + " (" + ac.getCoalition().getMembres().size() + " membres) ---");
            AgentFournisseur fournisseur = creerFournisseur();
            fournisseur.start();
            fournisseur.envoyerOffreInitiale(ac, billet);
            Thread.sleep(600);
            fournisseur.interrupt();
        }

        Thread.sleep(1000);

        for (AgentCoalition ac : agentsCoalitions) ac.interrupt();

        System.out.println("\n=====  [FIN Q2B IDP] Négociation finale IDP terminée.  =====");
    }

    private static void question2bIP() throws InterruptedException {
        System.out.println("\n=====  QUESTION 2B IP — Coalitions coopératives  =====");

        List<AgentAcheteur> acheteurs = creerAcheteurs();

        List<Coalition> meilleuresCoalitions = AlgorithmeIP.executerIP(acheteurs);

        System.out.println("\n----- COALITIONS OPTIMALES TROUVÉES PAR IP -----");
        for (Coalition c : meilleuresCoalitions) {
            System.out.println("  * " + c + " (valeur : " + c.calculerValeur() + ")");
        }

        List<AgentCoalition> agentsCoalitions = new ArrayList<>();
        int idx = 1;
        for (Coalition c : meilleuresCoalitions) {
            AgentCoalition ac = new AgentCoalition("IP_Coalition_" + idx++, c);
            agentsCoalitions.add(ac);
            ac.start();
        }

        System.out.println("\n----- NÉGOCIATION FINALE AVEC LES COALITIONS OPTIMALES (IP) -----");


        Service billet = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        for (AgentCoalition ac : agentsCoalitions) {
            System.out.println("\n--- Négociation avec " + ac.getIda() + " (" + ac.getCoalition().getMembres().size() + " membres) ---");
            AgentFournisseur fournisseur = creerFournisseur();
            fournisseur.start();

            fournisseur.envoyerOffreInitiale(ac, billet);
            Thread.sleep(600);
            fournisseur.interrupt();

        }

        Thread.sleep(1000);

        for (AgentCoalition ac : agentsCoalitions) ac.interrupt();

        System.out.println("\n=====  [FIN Q2B IP] Négociation finale IP terminée.  =====");
    }

    private static void question2bHybride() throws InterruptedException {

        System.out.println("\n=====  QUESTION 2B Hybride — Coalition Structure Generation Hybride (IP + IDP)  =====");

        // 1. Création des acheteurs
        List<AgentAcheteur> acheteurs = creerAcheteurs();

        // 2. Exécution de l’algorithme Hybride (IP + IDP + Bornage façon BOSS)
        List<Coalition> meilleuresCoalitions = AlgorithmeHybride.executerHybride(acheteurs);

        // 3. Affichage des coalitions optimales
        System.out.println("\n----- COALITIONS OPTIMALES TROUVÉES PAR L'ALGORITHME HYBRIDE -----");
        for (Coalition c : meilleuresCoalitions) {
            System.out.println("  * " + c + " (valeur : " + c.calculerValeur() + ")");
        }

        // 4. Transformation des coalitions en agents
        List<AgentCoalition> agentsCoalitions = new ArrayList<>();
        int idx = 1;
        for (Coalition c : meilleuresCoalitions) {
            AgentCoalition ac = new AgentCoalition("Hybride_Coalition_" + idx++, c);
            agentsCoalitions.add(ac);
            ac.start();
        }

        // 5. Lancement de la négociation finale
        System.out.println("\n----- NÉGOCIATION FINALE AVEC LES COALITIONS HYBRIDES -----");



        Service billet = new Service("Paris", "New York", "2023-12-25", "Air France", 1250.0);

        for (AgentCoalition ac : agentsCoalitions) {
            System.out.println("\n--- Négociation avec " + ac.getIda() +
                    " (" + ac.getCoalition().getMembres().size() + " membres) ---");
            AgentFournisseur fournisseur = creerFournisseur();
            fournisseur.start();

            fournisseur.envoyerOffreInitiale(ac, billet);
            Thread.sleep(600);
            fournisseur.interrupt();

        }

        // 6. Fin propre des threads
        Thread.sleep(1000);
        for (AgentCoalition ac : agentsCoalitions) ac.interrupt();

        System.out.println("\n=====  [FIN Q2B Hybride] Négociation finale Hybride terminée.  =====");
    }


    public static void separateur() {
        System.out.println("\n==============================================================================");
    }

    public static void main(String[] args) {
        try {
            question1();
            separateur();
            question2a();
            separateur();
            question2bIDP();
            separateur();
            question2bIP();
            separateur();
            question2bHybride();

            System.out.println("\n=====  FIN DE LA SIMULATION  =====");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Simulation interrompue : " + e.getMessage());
        }

        System.exit(0);
    }
}