package tn.isim.aquatrack.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "prises",

        foreignKeys = {
                @ForeignKey(
                        entity = Journee.class,
                        parentColumns = "idJournee",
                        childColumns = "idJournee",
                        onDelete = ForeignKey.CASCADE
                )
        },

        indices = {
                @Index(value = {"idJournee"})
        }
)
public class Prise {

    @PrimaryKey(autoGenerate = true)
    private long idPrise;

    private long idJournee;

    private int quantiteMl;

    private long heure;

    // Constructeur
    public Prise(long idJournee, int quantiteMl, long heure) {

        this.idJournee = idJournee;
        this.quantiteMl = quantiteMl;
        this.heure = heure;
    }

    // Getter et Setter de l'identifiant
    public long getIdPrise() {
        return idPrise;
    }

    public void setIdPrise(long idPrise) {
        this.idPrise = idPrise;
    }

    // Getter et Setter de la journée
    public long getIdJournee() {
        return idJournee;
    }

    public void setIdJournee(long idJournee) {
        this.idJournee = idJournee;
    }

    // Getter et Setter de la quantité
    public int getQuantiteMl() {
        return quantiteMl;
    }

    public void setQuantiteMl(int quantiteMl) {
        this.quantiteMl = quantiteMl;
    }

    // Getter et Setter de l'heure
    public long getHeure() {
        return heure;
    }

    public void setHeure(long heure) {
        this.heure = heure;
    }
}