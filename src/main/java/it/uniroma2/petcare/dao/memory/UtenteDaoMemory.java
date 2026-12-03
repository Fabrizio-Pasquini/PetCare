package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.model.GestoreStruttura;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Proprietario;
import it.uniroma2.petcare.model.Utente;

/*
 * Implementazione in memoria di UtenteDAO per la modalità Demo.
 * Precarica 2 Proprietari e 2 Gestori Struttura nel MemoryDataStore.
 */
public class UtenteDaoMemory implements UtenteDAO {

    private final MemoryDataStore dataStore;

    public UtenteDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
        inizializzaUtentiDemo();
    }

    private void inizializzaUtentiDemo() {
        if (dataStore.getUtente("proprietario1@petcare.it") != null) {
            return;
        }

        Utente p1 = new Proprietario(
                "Mario", "Rossi", new Indirizzo("Via Roma 10", "Roma"),
                "3331112222", "proprietario1@petcare.it", "MarioRossi123"
        );
        Utente p2 = new Proprietario(
                "Giulia", "Bianchi", new Indirizzo("Via Milano 25", "Roma"),
                "3332223333", "proprietario2@petcare.it", "GiuliaBianchi123"
        );
        Utente g1 = new GestoreStruttura(
                "Luca", "Verdi", new Indirizzo("Via Appia 50", "Roma"),
                "3334445555", "gestore1@petcare.it", "Gestore123", "12345678901"
        );
        Utente g2 = new GestoreStruttura(
                "Sara", "Neri", new Indirizzo("Via Tuscolana 88", "Roma"),
                "3336667777", "gestore2@petcare.it", "SaraNeri123", "98765432109"
        );

        dataStore.salvaUtente(p1);
        dataStore.salvaUtente(p2);
        dataStore.salvaUtente(g1);
        dataStore.salvaUtente(g2);
    }

    @Override
    public Utente trovaPerEmail(String email) {
        return dataStore.getUtente(email);
    }
}