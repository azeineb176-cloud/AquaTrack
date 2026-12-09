package tn.isim.aquatrack.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.model.JourneeAvecTotal;

@Dao
public interface JourneeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long inserer(Journee journee);

    @Update
    int modifier(Journee journee);

    @Delete
    int supprimer(Journee journee);

    @Query("SELECT * FROM journees ORDER BY date DESC")
    LiveData<List<Journee>> getToutesLesJournees();

    @Query("SELECT * FROM journees " +
            "WHERE date = :date LIMIT 1")
    Journee getJourneeParDate(String date);

    @Query("SELECT * FROM journees " +
            "WHERE date = :date LIMIT 1")
    LiveData<Journee> observerJourneeParDate(String date);

    @Query("SELECT * FROM journees " +
            "WHERE idJournee = :id LIMIT 1")
    LiveData<Journee> getJourneeParId(long id);

    // Ancienne méthode conservée pour les tests
    @Query("INSERT OR IGNORE INTO journees (date, objectifMl) " +
            "VALUES (:date, COALESCE(" +
            "(SELECT objectifMl FROM journees " +
            "WHERE date < :date ORDER BY date DESC LIMIT 1), " +
            ":objectifParDefaut))")
    void assurerJournee(
            String date,
            int objectifParDefaut
    );

    // Récupérer le dernier objectif enregistré
    @Query("SELECT objectifMl FROM journees " +
            "WHERE date <= :date " +
            "ORDER BY date DESC LIMIT 1")
    Integer getDernierObjectif(String date);

    // Historique avec consommation totale (du plus récent au plus ancien)
    @Query("SELECT j.idJournee AS idJournee, " +
            "j.date AS date, " +
            "j.objectifMl AS objectifMl, " +
            "COALESCE(SUM(p.quantiteMl), 0) AS totalMl " +
            "FROM journees j " +
            "LEFT JOIN prises p " +
            "ON j.idJournee = p.idJournee " +
            "GROUP BY j.idJournee, j.date, j.objectifMl " +
            "ORDER BY j.date DESC")
    LiveData<List<JourneeAvecTotal>> getHistoriqueAvecTotauxDesc();

    // Historique avec consommation totale (du plus ancien au plus récent)
    @Query("SELECT j.idJournee AS idJournee, " +
            "j.date AS date, " +
            "j.objectifMl AS objectifMl, " +
            "COALESCE(SUM(p.quantiteMl), 0) AS totalMl " +
            "FROM journees j " +
            "LEFT JOIN prises p " +
            "ON j.idJournee = p.idJournee " +
            "GROUP BY j.idJournee, j.date, j.objectifMl " +
            "ORDER BY j.date ASC")
    LiveData<List<JourneeAvecTotal>> getHistoriqueAvecTotauxAsc();

    // Historique avec consommation totale (par défaut DESC)
    @Query("SELECT j.idJournee AS idJournee, " +
            "j.date AS date, " +
            "j.objectifMl AS objectifMl, " +
            "COALESCE(SUM(p.quantiteMl), 0) AS totalMl " +
            "FROM journees j " +
            "LEFT JOIN prises p " +
            "ON j.idJournee = p.idJournee " +
            "GROUP BY j.idJournee, j.date, j.objectifMl " +
            "ORDER BY j.date DESC")
    LiveData<List<JourneeAvecTotal>> getHistoriqueAvecTotaux();
}