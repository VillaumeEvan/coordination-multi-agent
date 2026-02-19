package model;

public class Offre {
    private double prix;
    private Service service;
    private String emetteurId;

    public Offre(double prix, Service service, String emetteurId) {
        this.prix = prix;
        this.service = service;
        this.emetteurId = emetteurId;
    }

    public double getPrix() { return prix; }
    public Service getService() { return service; }
    public String getEmetteurId() { return emetteurId;  }
}
