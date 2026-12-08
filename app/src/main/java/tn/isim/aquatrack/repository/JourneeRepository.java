package tn.isim.aquatrack.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.aquatrack.data.dao.JourneeDao;
import tn.isim.aquatrack.data.database.AquaDatabase;
import tn.isim.aquatrack.data.entity.Journee;

public class JourneeRepository {

    private final JourneeDao journeeDao;

    // Exécution des écritures en arrière-plan
    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Constructeur
    public JourneeRepository(Application application) {

        AquaDatabase database =
                AquaDatabase.getInstance(application);

        journeeDao = database.journeeDao();
    }

    // Observer toutes les journées
    public LiveData<List<Journee>> getToutesLesJournees() {
        return journeeDao.getToutesLesJournees();
    }

    // Observer une journée par sa date
    public LiveData<Journee> observerJourneeParDate(String date) {
        return journeeDao.observerJourneeParDate(date);
    }

    // Observer une journée par son identifiant
    public LiveData<Journee> getJourneeParId(long id) {
        return journeeDao.getJourneeParId(id);
    }

    // Ajouter une journée
    public void inserer(Journee journee) {
        executor.execute(() -> journeeDao.inserer(journee));
    }

    // Modifier une journée
    public void modifier(Journee journee) {
        executor.execute(() -> journeeDao.modifier(journee));
    }

    // Supprimer une journée
    public void supprimer(Journee journee) {
        executor.execute(() -> journeeDao.supprimer(journee));
    }
}