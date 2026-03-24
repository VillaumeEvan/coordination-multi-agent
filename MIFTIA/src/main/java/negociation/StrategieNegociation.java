package negociation;

public abstract class StrategieNegociation {
    protected double valeurDepart;
    protected int maxSoumissions;
    protected int nombreSoumissionsActuelles;

    public StrategieNegociation(double valeurDepart, int maxSoumissions) {
        this.valeurDepart = valeurDepart;
        this.maxSoumissions = maxSoumissions;
        this.nombreSoumissionsActuelles = 0;
    }

    public double getValeurDepart() { return valeurDepart; }
    public int getMaxSoumissions() { return maxSoumissions; }
    public int getNombreSoumissionsActuelles() { return nombreSoumissionsActuelles; }

    public void incrementerSoumissions() {
        this.nombreSoumissionsActuelles++;
    }

    public boolean peutEncoreSoumettre() {
        return this.nombreSoumissionsActuelles < this.maxSoumissions;
    }

    public abstract double calculerProchaineOffre(double offrePrecedente);
}