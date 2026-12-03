package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Prenotazione;
import java.util.ArrayList;
import java.util.List;

/*
 * Implementazione in memoria di PrenotazioneDAO.
 * Si appoggia al Singleton MemoryDataStore per leggere e scrivere i dati.
 */
public class PrenotazioneDaoMemory implements PrenotazioneDAO {

    private final MemoryDataStore dataStore;

    public PrenotazioneDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
    }

    @Override
    public void salva(Prenotazione prenotazione) throws DAOException {
        if (prenotazione == null) {
            throw new DAOException("Impossibile salvare una prenotazione null.");
        }
        Prenotazione daSalvare = prenotazione;
        if (prenotazione.getId() <= 0) {
            daSalvare = new Prenotazione(
                    dataStore.prossimoIdPrenotazione(),
                    prenotazione.getProprietarioEmail(),
                    prenotazione.getAnimaleId(),
                    prenotazione.getStrutturaId(),
                    prenotazione.getServizio(),
                    prenotazione.getDataInizio(),
                    prenotazione.getDataFine()
            );
            daSalvare.ripristinaStato(
                    prenotazione.getStato(),
                    prenotazione.getMotivoRifiuto(),
                    prenotazione.getDiarioAttivita()
            );
        }
        dataStore.salvaPrenotazione(daSalvare);
    }

    @Override
    public Prenotazione trovaPerId(int id) {
        return dataStore.getPrenotazione(id);
    }

    // Restituisce tutte le prenotazioni di un proprietario specifico
    @Override
    public List<Prenotazione> trovaPerProprietario(String proprietarioEmail) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (proprietarioEmail == null) {
            return risultato;
        }
        String emailTarget = proprietarioEmail.trim().toLowerCase();
        for (Prenotazione p : dataStore.getTuttePrenotazioni().values()) {
            if (p.getProprietarioEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    // Restituisce tutte le prenotazioni di una struttura specifica
    @Override
    public List<Prenotazione> trovaPerStruttura(int strutturaId) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : dataStore.getTuttePrenotazioni().values()) {
            if (p.getStrutturaId() == strutturaId) {
                risultato.add(p);
            }
        }
        return risultato;
    }

    // Aggiorna stato (confermata/rifiutata), motivo del rifiuto e attività del diario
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