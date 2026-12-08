package tn.isim.aquatrack.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.aquatrack.data.dao.PriseDao;
import tn.isim.aquatrack.data.database.AquaDatabase;
import tn.isim.aquatrack.data.entity.Prise;

public class PriseRepository {

    private final PriseDao priseDao;

    // Exécution des écritures en arrière-plan
    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Constructeur
    public PriseRepository(Application application) {

        AquaDatabase database =
                AquaDatabase.getInstance(application);

        priseDao = database.priseDao();
    }

    // Ajouter une prise d'eau
    public void inserer(Prise prise) {
        executor.execute(() -> priseDao.inserer(prise));
    }

    // Modifier une prise d'eau
    public void modifier(Prise prise) {
        executor.execute(() -> priseDao.modifier(prise));
    }

    // Supprimer une prise d'eau
    public void supprimer(Prise prise) {
        executor.execute(() -> priseDao.supprimer(prise));
    }

    // Observer les prises d'une journée
    public LiveData<List<Prise>> getPrisesParJournee(
            long idJournee) {

        return priseDao.getPrisesParJournee(idJournee);
    }

    // Observer une prise précise
    public LiveData<Prise> getPriseParId(long idPrise) {

        return priseDao.getPriseParId(idPrise);
    }

    // Observer la consommation totale
    public LiveData<Long> getTotalParJournee(
            long idJournee) {

        return priseDao.getTotalParJournee(idJournee);
    }
}