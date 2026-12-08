package tn.isim.aquatrack.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.repository.JourneeRepository;

public class JourneeViewModel extends AndroidViewModel {

    private final JourneeRepository repository;

    private final LiveData<List<Journee>> toutesLesJournees;

    public JourneeViewModel(@NonNull Application application) {
        super(application);

        repository = new JourneeRepository(application);

        toutesLesJournees =
                repository.getToutesLesJournees();
    }

    public LiveData<List<Journee>> getToutesLesJournees() {
        return toutesLesJournees;
    }

    public LiveData<Journee> observerJourneeParDate(String date) {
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

    // Création automatique de la journée
    public void assurerJournee(String date, int objectifParDefaut) {
        repository.assurerJournee(date, objectifParDefaut);
    }
}