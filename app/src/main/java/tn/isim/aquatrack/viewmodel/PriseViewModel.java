package tn.isim.aquatrack.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

import tn.isim.aquatrack.data.entity.Prise;
import tn.isim.aquatrack.repository.PriseRepository;

public class PriseViewModel extends AndroidViewModel {

    private final PriseRepository repository;

    // Constructeur
    public PriseViewModel(@NonNull Application application) {
        super(application);

        repository = new PriseRepository(application);
    }

    // Ajouter une prise d'eau
    public void inserer(Prise prise) {
        repository.inserer(prise);
    }

    // Modifier une prise d'eau
    public void modifier(Prise prise) {
        repository.modifier(prise);
    }

    // Supprimer une prise d'eau
    public void supprimer(Prise prise) {
        repository.supprimer(prise);
    }

    // Observer les prises d'une journée
    public LiveData<List<Prise>> getPrisesParJournee(
            long idJournee) {

        return repository.getPrisesParJournee(idJournee);
    }

    // Observer une prise précise
    public LiveData<Prise> getPriseParId(long idPrise) {

        return repository.getPriseParId(idPrise);
    }

    // Observer le total consommé
    public LiveData<Long> getTotalParJournee(
            long idJournee) {

        return repository.getTotalParJournee(idJournee);
    }
}