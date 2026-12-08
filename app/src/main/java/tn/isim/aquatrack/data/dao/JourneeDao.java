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

    // Ajouter une journée sans créer de doublon
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long inserer(Journee journee);

    // Modifier une journée existante
    @Update
    int modifier(Journee journee);

    // Supprimer une journée
    @Delete
    int supprimer(Journee journee);

    // Récupérer toutes les journées
    @Query("SELECT * FROM journees ORDER BY date DESC")
    LiveData<List<Journee>> getToutesLesJournees();

    // Rechercher une journée par sa date
    @Query("SELECT * FROM journees WHERE date = :date LIMIT 1")
    Journee getJourneeParDate(String date);

    // Observer une journée par sa date
    @Query("SELECT * FROM journees WHERE date = :date LIMIT 1")
    LiveData<Journee> observerJourneeParDate(String date);

    // Rechercher une journée par son identifiant
    @Query("SELECT * FROM journees WHERE idJournee = :id LIMIT 1")
    LiveData<Journee> getJourneeParId(long id);
}