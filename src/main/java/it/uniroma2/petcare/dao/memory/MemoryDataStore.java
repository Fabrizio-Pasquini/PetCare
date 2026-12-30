package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.model.Animale;
import it.uniroma2.petcare.model.Notifica;
import it.uniroma2.petcare.model.Prenotazione;
import it.uniroma2.petcare.model.Struttura;
import it.uniroma2.petcare.model.Utente;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Archivio centralizzato in RAM (Singleton) usato dai DAO Memory nella modalita' Demo.
// Simula un database in memoria con generatori di ID auto-incrementali per prenotazioni e notifiche.
@SuppressWarnings("java:S6548")
public class MemoryDataStore {

    private static final MemoryDataStore INSTANCE = new MemoryDataStore();

    private final Map<String, Utente> utenti = new ConcurrentHashMap<>();
    private final Map<Integer, Animale> animali = new ConcurrentHashMap<>();
    private final Map<Integer, Struttura> strutture = new ConcurrentHashMap<>();
    private final Map<Integer, Prenotazione> prenotazioni = new ConcurrentHashMap<>();
    private final Map<Integer, Notifica> notifiche = new ConcurrentHashMap<>();

    // Contatori atomici che simulano l'AUTO_INCREMENT di MySQL per le entita' create a runtime
    private final AtomicInteger prenotazioneId = new AtomicInteger(1);
    private final AtomicInteger notificaId = new AtomicInteger(1);

    private MemoryDataStore() {
        // Costruttore privato per il pattern Singleton
    }

    public static MemoryDataStore getInstance() {
        return INSTANCE;
    }

    // --- UTENTI ---

    public void salvaUtente(Utente utente) {
        utenti.put(utente.getEmail().toLowerCase(), utente);
    }

    public Utente getUtente(String email) {
        return (email == null) ? null : utenti.get(email.trim().toLowerCase());
    }

    // --- ANIMALI ---

    public void salvaAnimale(Animale animale) {
        animali.put(animale.getId(), animale);
    }

    public Animale getAnimale(int id) {
        return animali.get(id);
    }

    public Map<Integer, Animale> getTuttiAnimali() {
        return new ConcurrentHashMap<>(animali);
    }

    // --- STRUTTURE ---

    public void salvaStruttura(Struttura struttura) {
        strutture.put(struttura.getId(), struttura);
    }

    public Struttura getStruttura(int id) {
        return strutture.get(id);
    }

    public Map<Integer, Struttura> getTutteStrutture() {
        return new ConcurrentHashMap<>(strutture);
    }

    // --- PRENOTAZIONI ---

    public int prossimoIdPrenotazione() {
        return prenotazioneId.getAndIncrement();
    }

    public void salvaPrenotazione(Prenotazione prenotazione) {
        prenotazioni.put(prenotazione.getId(), prenotazione);
    }

    public Prenotazione getPrenotazione(int id) {
        return prenotazioni.get(id);
    }

    public Map<Integer, Prenotazione> getTuttePrenotazioni() {
        return new ConcurrentHashMap<>(prenotazioni);
    }

    // --- NOTIFICHE ---

    public int prossimoIdNotifica() {
        return notificaId.getAndIncrement();
    }

    public void salvaNotifica(Notifica notifica) {
        notifiche.put(notifica.getId(), notifica);
    }

    public Map<Integer, Notifica> getTutteNotifiche() {
        return new ConcurrentHashMap<>(notifiche);
    }

    // Azzera tutto l'archivio e i contatori (usato dai test JUnit per partire sempre da uno stato pulito)
    public void svuotaTutto() {
        utenti.clear();
        animali.clear();
        strutture.clear();
        prenotazioni.clear();
        notifiche.clear();

        prenotazioneId.set(1);
        notificaId.set(1);
    }
}
