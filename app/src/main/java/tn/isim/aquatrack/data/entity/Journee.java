package tn.isim.aquatrack.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "journees",
        indices = {
                @Index(value = {"date"}, unique = true)
        }
)
public class Journee {

    @PrimaryKey(autoGenerate = true)
    private long idJournee;

    @NonNull
    private String date;

    private int objectifMl;

    // Constructeur
    public Journee(@NonNull String date, int objectifMl) {
        this.date = date;
        this.objectifMl = objectifMl;
    }

    public long getIdJournee() {
        return idJournee;
    }

    public void setIdJournee(long idJournee) {
        this.idJournee = idJournee;
    }

    @NonNull
    public String getDate() {
        return date;
    }

    public void setDate(@NonNull String date) {
        this.date = date;
    }

    public int getObjectifMl() {
        return objectifMl;
    }

    public void setObjectifMl(int objectifMl) {
        this.objectifMl = objectifMl;
    }
}