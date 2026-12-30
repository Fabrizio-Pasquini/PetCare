package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.DemoDataProvider;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.model.Struttura;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// DAO in memoria in sola lettura per le strutture (modalita' Demo), appoggiato a MemoryDataStore
public class StrutturaDaoMemory implements StrutturaDAO {

    private final MemoryDataStore dataStore;

    public StrutturaDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
        inizializzaStruttureDemo();
    }

    // Precarica in RAM le strutture demo di DemoDataProvider se l'archivio e' vuoto
    private void inizializzaStruttureDemo() {
        if (!dataStore.getTutteStrutture().isEmpty()) {
            return;
        }
        for (Struttura struttura : DemoDataProvider.creaStruttureDemo()) {
            dataStore.salvaStruttura(struttura);
        }
    }

    // Cerca una singola struttura in memoria tramite ID; torna null se non esiste
    @Override
    public Struttura trovaPerId(int id) {
        return dataStore.getStruttura(id);
    }

    // Restituisce tutte le strutture gestite da un certo gestore ordinate per ID crescente
    @Override
    public List<Struttura> trovaPerGestore(String gestoreEmail) {
        List<Struttura> risultato = new ArrayList<>();
        if (gestoreEmail == null || gestoreEmail.trim().isEmpty()) {
            return risultato;
        }
        String emailTarget = gestoreEmail.trim().toLowerCase();
        for (Struttura s : dataStore.getTutteStrutture().values()) {
            if (s.getGestoreEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(s);
            }
        }
        risultato.sort(Comparator.comparingInt(Struttura::getId));
        return risultato;
    }

    // Restituisce tutte le strutture presenti in memoria ordinate per ID crescente
    @Override
    public List<Struttura> trovaTutte() {
        List<Struttura> risultato = new ArrayList<>(dataStore.getTutteStrutture().values());
        risultato.sort(Comparator.comparingInt(Struttura::getId));
        return risultato;
    }
}
