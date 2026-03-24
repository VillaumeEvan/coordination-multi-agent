package model;

public class ContraintesAcheteur {
    private double budgetMax;
    private int nbNegociation;

    public ContraintesAcheteur(double budgetMax, int nbNegociation) {
        this.budgetMax = budgetMax;
        this.nbNegociation = nbNegociation;
    }

    public double getBudgetMax() { return budgetMax; }
    public int getnbNegociation() { return nbNegociation; }
}