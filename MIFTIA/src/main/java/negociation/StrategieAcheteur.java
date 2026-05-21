package negociation;

public class StrategieAcheteur extends StrategieNegociation {
    private double tauxCroissanceMax;

    public StrategieAcheteur(double valeurDepart, int maxSoumissions, double tauxCroissanceMax) {
        super(valeurDepart, maxSoumissions);
        this.tauxCroissanceMax = tauxCroissanceMax;
    }

    public double getTauxCroissanceMax() { return tauxCroissanceMax; }

    @Override
    public double calculerProchaineOffre(double offrePrecedente) {
        return offrePrecedente * (1 + tauxCroissanceMax);
    }
}