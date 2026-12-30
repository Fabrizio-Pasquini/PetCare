package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.DemoDataProvider;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.model.Utente;

// DAO in memoria per gli utenti (modalita' Demo), appoggiato al Singleton MemoryDataStore
public class UtenteDaoMemory implements UtenteDAO {

    private final MemoryDataStore dataStore;

    public UtenteDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
        inizializzaUtentiDemo();
    }

    // Precarica in RAM gli utenti demo di DemoDataProvider se non sono gia' presenti
    private void inizializzaUtentiDemo() {
        for (Utente utente : DemoDataProvider.creaUtentiDemo()) {
            if (dataStore.getUtente(utente.getEmail()) == null) {
                dataStore.salvaUtente(utente);
            }
        }
    }

    // Cerca un utente in memoria tramite email; torna null se non esiste
    @Override
    public Utente trovaPerEmail(String email) {
        return dataStore.getUtente(email);
    }
}
