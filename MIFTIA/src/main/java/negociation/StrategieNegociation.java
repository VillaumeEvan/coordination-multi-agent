package negociation;

public abstract class StrategieNegociation {
    protected double ratioDepart;
    protected int maxSoumissions;
    protected int nombreSoumissionsActuelles;

    public StrategieNegociation(double ratioDepart, int maxSoumissions) {
        this.ratioDepart = ratioDepart;
        this.maxSoumissions = maxSoumissions;
        this.nombreSoumissionsActuelles = 0;
    }

    public double getRatioDepart() { return ratioDepart; }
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