package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Prenotazione;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// DAO in memoria per le prenotazioni (modalità Demo), appoggiato a MemoryDataStore
public class PrenotazioneDaoMemory implements PrenotazioneDAO {

    private final MemoryDataStore dataStore;

    public PrenotazioneDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
    }

    // Salva una nuova prenotazione generando sempre un nuovo ID progressivo e lo restituisce
    @Override
    public int salva(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile salvare una prenotazione null.");
        }
        int idGenerato = dataStore.prossimoIdPrenotazione();
        Prenotazione daSalvare = new Prenotazione(
                idGenerato,
                prenotazione.getProprietarioEmail(),
                prenotazione.getAnimaleId(),
                prenotazione.getStrutturaId(),
                prenotazione.getServizio(),
                prenotazione.getDataInizio(),
                prenotazione.getDataFine()
        );
        daSalvare.ripristinaStato(
                prenotazione.getStato(),
                prenotazione.getMotivoRifiuto()
        );
        dataStore.salvaPrenotazione(daSalvare);
        return idGenerato;
    }

    // Cerca una prenotazione in memoria tramite ID; torna null se non esiste
    @Override
    public Prenotazione trovaPerId(int id) {
        if (id <= 0) {
            return null;
        }
        return dataStore.getPrenotazione(id);
    }

    // Restituisce tutte le prenotazioni di un certo proprietario ordinate per ID crescente
    @Override
    public List<Prenotazione> trovaPerProprietario(String proprietarioEmail) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            return risultato;
        }
        String emailTarget = proprietarioEmail.trim().toLowerCase();
        for (Prenotazione p : dataStore.getTuttePrenotazioni().values()) {
            if (p.getProprietarioEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(p);
            }
        }
        risultato.sort(Comparator.comparingInt(Prenotazione::getId));
        return risultato;
    }

    // Restituisce tutte le prenotazioni associate a una certa struttura ordinate per ID crescente
    @Override
    public List<Prenotazione> trovaPerStruttura(int strutturaId) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (strutturaId <= 0) {
            return risultato;
        }
        for (Prenotazione p : dataStore.getTuttePrenotazioni().values()) {
            if (p.getStrutturaId() == strutturaId) {
                risultato.add(p);
            }
        }
        risultato.sort(Comparator.comparingInt(Prenotazione::getId));
        return risultato;
    }

    // Aggiorna stato e motivo di rifiuto di una prenotazione già salvata
    @Override
    public void aggiorna(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile aggiornare una prenotazione null.");
        }
        if (dataStore.getPrenotazione(prenotazione.getId()) == null) {
            throw new DAOException("Prenotazione non trovata con ID: " + prenotazione.getId());
        }
        dataStore.salvaPrenotazione(prenotazione);
    }
}
