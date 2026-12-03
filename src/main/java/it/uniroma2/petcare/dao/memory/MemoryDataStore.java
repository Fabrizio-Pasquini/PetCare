package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.model.Animale;
import it.uniroma2.petcare.model.Notifica;
import it.uniroma2.petcare.model.Prenotazione;
import it.uniroma2.petcare.model.Struttura;
import it.uniroma2.petcare.model.Utente;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * Archivio centralizzato in RAM (pattern Singleton) usato dai DAO.
 * Simula un database in memoria con generatori di ID auto-incrementali.
 */
@SuppressWarnings("java:S6548")
public class MemoryDataStore {

    private static final MemoryDataStore INSTANCE = new MemoryDataStore();

    private final Map<String, Utente> utenti = new ConcurrentHashMap<>();
    private final Map<Integer, Animale> animali = new ConcurrentHashMap<>();
    private final Map<Integer, Struttura> strutture = new ConcurrentHashMap<>();
    private final Map<Integer, Prenotazione> prenotazioni = new ConcurrentHashMap<>();
    private final Map<Integer, Notifica> notifiche = new ConcurrentHashMap<>();

    // Generatori di ID univoci (equivalenti all'AUTO_INCREMENT di MySQL)
    private final AtomicInteger animaleId = new AtomicInteger(1);
    private final AtomicInteger strutturaId = new AtomicInteger(1);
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

    public int prossimoIdAnimale() {
        return animaleId.getAndIncrement();
    }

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

    public int prossimoIdStruttura() {
        return strutturaId.getAndIncrement();
    }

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

    // --- UTILITY (per test JUnit o reset della sessione demo) ---

    public void svuotaTutto() {
        utenti.clear();
        animali.clear();
        strutture.clear();
        prenotazioni.clear();
        notifiche.clear();

        animaleId.set(1);
        strutturaId.set(1);
        prenotazioneId.set(1);
        notificaId.set(1);
    }
}