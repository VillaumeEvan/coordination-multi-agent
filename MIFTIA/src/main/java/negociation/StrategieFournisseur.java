package negociation;

public class StrategieFournisseur extends StrategieNegociation {
    private double tauxDecroissanceMax;

    public StrategieFournisseur(double valeurDepart, int maxSoumissions, double tauxDecroissanceMax) {
        super(valeurDepart, maxSoumissions);
        this.tauxDecroissanceMax = tauxDecroissanceMax;
    }

    public double getTauxDecroissanceMax() { return tauxDecroissanceMax; }

    @Override
    public double calculerProchaineOffre(double offrePrecedente) {
        // Le fournisseur baisse son offre pour tenter de convaincre l'acheteur
        return offrePrecedente * (1 - tauxDecroissanceMax);
    }
}