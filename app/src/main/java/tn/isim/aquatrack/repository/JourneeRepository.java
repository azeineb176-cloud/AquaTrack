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
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.util.PreferencesUtilisateur;

public class JourneeRepository {

    private final JourneeDao journeeDao;

    private final PreferencesUtilisateur preferences;

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public JourneeRepository(Application application) {

        AquaDatabase database =
                AquaDatabase.getInstance(application);

        journeeDao = database.journeeDao();

        preferences =
                new PreferencesUtilisateur(application);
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

    // Modifier la journée et sauvegarder l'objectif
    public void modifier(Journee journee) {

        executor.execute(() -> {

            int lignesModifiees =
                    journeeDao.modifier(journee);

            if (lignesModifiees > 0
                    && journee.getDate()
                    .equals(DateUtil.aujourdhui())) {

                preferences.setObjectifMl(
                        journee.getObjectifMl()
                );
            }
        });
    }

    public void supprimer(Journee journee) {

        executor.execute(() ->
                journeeDao.supprimer(journee));
    }

    // Créer une journée avec l'objectif préféré
    public void assurerJournee(
            String date,
            int objectifParDefaut) {

        executor.execute(() -> {

            // Initialiser les préférences
            // sans perdre l'ancien objectif
            if (!preferences.contientObjectif()) {

                Integer ancienObjectif =
                        journeeDao.getDernierObjectif(date);

                int objectifInitial =
                        ancienObjectif != null
                                && ancienObjectif > 0
                                ? ancienObjectif
                                : objectifParDefaut;

                preferences.setObjectifMl(
                        objectifInitial
                );
            }

            // Récupérer l'objectif sauvegardé
            int objectif =
                    preferences.getObjectifMl(
                            objectifParDefaut
                    );

            // Créer la journée si elle n'existe pas
            Journee journee = new Journee(
                    date,
                    objectif
            );

            journeeDao.inserer(journee);
        });
    }

    public LiveData<List<JourneeAvecTotal>>
    getHistoriqueAvecTotaux() {

        return getHistoriqueAvecTotaux(preferences.getTri());
    }

    public LiveData<List<JourneeAvecTotal>>
    getHistoriqueAvecTotaux(String tri) {

        if (PreferencesUtilisateur.TRI_ANCIEN.equals(tri)) {

            return journeeDao.getHistoriqueAvecTotauxAsc();
        }

        return journeeDao.getHistoriqueAvecTotauxDesc();
    }
}