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

@Dao
public interface JourneeDao {

    // Ajouter une journée
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long inserer(Journee journee);

    // Modifier une journée
    @Update
    int modifier(Journee journee);

    // Supprimer une journée
    @Delete
    int supprimer(Journee journee);

    // Observer toutes les journées
    @Query("SELECT * FROM journees ORDER BY date DESC")
    LiveData<List<Journee>> getToutesLesJournees();

    // Rechercher une journée par sa date
    @Query("SELECT * FROM journees WHERE date = :date LIMIT 1")
    Journee getJourneeParDate(String date);

    // Observer une journée par sa date
    @Query("SELECT * FROM journees WHERE date = :date LIMIT 1")
    LiveData<Journee> observerJourneeParDate(String date);

    // Observer une journée par son identifiant
    @Query("SELECT * FROM journees WHERE idJournee = :id LIMIT 1")
    LiveData<Journee> getJourneeParId(long id);

    // Créer une journée en conservant le dernier objectif
    @Query("INSERT OR IGNORE INTO journees (date, objectifMl) " +
            "VALUES (:date, COALESCE(" +
            "(SELECT objectifMl FROM journees " +
            "WHERE date < :date ORDER BY date DESC LIMIT 1), " +
            ":objectifParDefaut))")
    void assurerJournee(String date, int objectifParDefaut);
}