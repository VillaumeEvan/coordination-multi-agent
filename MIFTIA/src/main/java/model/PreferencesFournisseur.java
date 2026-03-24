package model;

import java.util.Date;

public class PreferencesFournisseur {
    private Date dateMiseEnVenteSouhaitee;

    public PreferencesFournisseur(Date dateMiseEnVenteSouhaitee) {
        this.dateMiseEnVenteSouhaitee = dateMiseEnVenteSouhaitee;
    }

    public Date getDateMiseEnVenteSouhaitee() { return dateMiseEnVenteSouhaitee; }

    public void setDateMiseEnVenteSouhaitee(Date date) { this.dateMiseEnVenteSouhaitee = date; }
}