package tn.isim.aquatrack.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import tn.isim.aquatrack.data.dao.JourneeDao;
import tn.isim.aquatrack.data.database.AquaDatabase;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.model.JourneeAvecTotal;

public class JourneeRepository {

    private final JourneeDao journeeDao;

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public JourneeRepository(Application application) {

        AquaDatabase database =
                AquaDatabase.getInstance(application);

        journeeDao = database.journeeDao();
    }

    public LiveData<List<Journee>> getToutesLesJournees() {

        return journeeDao.getToutesLesJournees();
    }

    public LiveData<Journee> observerJourneeParDate(
            String date) {

        return journeeDao.observerJourneeParDate(date);
    }

    public LiveData<Journee> getJourneeParId(long id) {

        return journeeDao.getJourneeParId(id);
    }

    public void inserer(Journee journee) {

        executor.execute(() ->
                journeeDao.inserer(journee));
    }

    public void modifier(Journee journee) {

        executor.execute(() ->
                journeeDao.modifier(journee));
    }

    public void supprimer(Journee journee) {

        executor.execute(() ->
                journeeDao.supprimer(journee));
    }

    public void assurerJournee(
            String date,
            int objectifParDefaut) {

        executor.execute(() ->
                journeeDao.assurerJournee(
                        date,
                        objectifParDefaut
                ));
    }

    // Historique avec les totaux
    public LiveData<List<JourneeAvecTotal>>
    getHistoriqueAvecTotaux() {

        return journeeDao.getHistoriqueAvecTotaux();
    }
}