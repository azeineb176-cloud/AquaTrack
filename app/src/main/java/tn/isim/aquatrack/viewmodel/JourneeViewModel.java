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

    // Constructeur
    public JourneeViewModel(@NonNull Application application) {
        super(application);

        repository = new JourneeRepository(application);

        toutesLesJournees =
                repository.getToutesLesJournees();
    }

    // Observer toutes les journées
    public LiveData<List<Journee>> getToutesLesJournees() {
        return toutesLesJournees;
    }

    // Observer une journée par sa date
    public LiveData<Journee> observerJourneeParDate(String date) {
        return repository.observerJourneeParDate(date);
    }

    // Observer une journée par son identifiant
    public LiveData<Journee> getJourneeParId(long id) {
        return repository.getJourneeParId(id);
    }

    // Ajouter une journée
    public void inserer(Journee journee) {
        repository.inserer(journee);
    }

    // Modifier une journée
    public void modifier(Journee journee) {
        repository.modifier(journee);
    }

    // Supprimer une journée
    public void supprimer(Journee journee) {
        repository.supprimer(journee);
    }
}