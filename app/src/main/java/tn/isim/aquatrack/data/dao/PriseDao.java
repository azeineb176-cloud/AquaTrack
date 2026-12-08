package tn.isim.aquatrack.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import tn.isim.aquatrack.data.entity.Prise;

@Dao
public interface PriseDao {

    // Ajouter une prise d'eau
    @Insert
    long inserer(Prise prise);

    // Modifier une prise d'eau
    @Update
    int modifier(Prise prise);

    // Supprimer une prise d'eau
    @Delete
    int supprimer(Prise prise);

    // Observer les prises d'une journée
    @Query("SELECT * FROM prises " +
            "WHERE idJournee = :idJournee " +
            "ORDER BY heure DESC, idPrise DESC")
    LiveData<List<Prise>> getPrisesParJournee(long idJournee);

    // Observer une prise par son identifiant
    @Query("SELECT * FROM prises " +
            "WHERE idPrise = :idPrise LIMIT 1")
    LiveData<Prise> getPriseParId(long idPrise);

    // Calculer la consommation totale d'une journée
    @Query("SELECT COALESCE(SUM(quantiteMl), 0) " +
            "FROM prises WHERE idJournee = :idJournee")
    LiveData<Long> getTotalParJournee(long idJournee);
}