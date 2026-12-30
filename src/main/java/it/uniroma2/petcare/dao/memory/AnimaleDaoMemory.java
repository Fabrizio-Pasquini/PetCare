package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.DemoDataProvider;
import it.uniroma2.petcare.model.Animale;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// DAO in memoria in sola lettura per gli animali (modalita' Demo), appoggiato a MemoryDataStore
public class AnimaleDaoMemory implements AnimaleDAO {

    private final MemoryDataStore dataStore;

    public AnimaleDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
        inizializzaAnimaliDemo();
    }

    // Precarica in RAM gli animali demo di DemoDataProvider se l'archivio e' vuoto
    private void inizializzaAnimaliDemo() {
        if (!dataStore.getTuttiAnimali().isEmpty()) {
            return;
        }
        for (Animale animale : DemoDataProvider.creaAnimaliDemo()) {
            dataStore.salvaAnimale(animale);
        }
    }

    // Cerca un singolo animale in memoria tramite ID; torna null se non esiste
    @Override
    public Animale trovaPerId(int id) {
        return dataStore.getAnimale(id);
    }

    // Restituisce tutti gli animali di un proprietario ordinati per ID crescente (come su MySQL e CSV)
    @Override
    public List<Animale> trovaPerProprietario(String proprietarioEmail) {
        List<Animale> risultato = new ArrayList<>();
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return risultato;
        }
        String emailTarget = proprietarioEmail.trim().toLowerCase();
        for (Animale a : dataStore.getTuttiAnimali().values()) {
            if (a.getProprietarioEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(a);
            }
        }
        risultato.sort(Comparator.comparingInt(Animale::getId));
        return risultato;
    }
}
