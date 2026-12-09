package tn.isim.aquatrack.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.model.JourneeAvecTotal;
import tn.isim.aquatrack.repository.JourneeRepository;

public class JourneeViewModel extends AndroidViewModel {

    private final JourneeRepository repository;

    private final LiveData<List<Journee>>
            toutesLesJournees;

    private final LiveData<List<JourneeAvecTotal>>
            historiqueAvecTotaux;

    public JourneeViewModel(
            @NonNull Application application) {

        super(application);

        repository = new JourneeRepository(application);

        toutesLesJournees =
                repository.getToutesLesJournees();

        historiqueAvecTotaux =
                repository.getHistoriqueAvecTotaux();
    }

    public LiveData<List<Journee>> getToutesLesJournees() {

        return toutesLesJournees;
    }

    public LiveData<Journee> observerJourneeParDate(
            String date) {

        return repository.observerJourneeParDate(date);
    }

    public LiveData<Journee> getJourneeParId(long id) {

        return repository.getJourneeParId(id);
    }

    public void inserer(Journee journee) {

        repository.inserer(journee);
    }

    public void modifier(Journee journee) {

        repository.modifier(journee);
    }

    public void supprimer(Journee journee) {

        repository.supprimer(journee);
    }

    public void assurerJournee(
            String date,
            int objectifParDefaut) {

        repository.assurerJournee(
                date,
                objectifParDefaut
        );
    }

    // Historique avec les totaux
    public LiveData<List<JourneeAvecTotal>>
    getHistoriqueAvecTotaux() {

        return repository.getHistoriqueAvecTotaux();
    }

    public LiveData<List<JourneeAvecTotal>>
    getHistoriqueAvecTotaux(String tri) {

        return repository.getHistoriqueAvecTotaux(tri);
    }
}