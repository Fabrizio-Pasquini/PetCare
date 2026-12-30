package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Prenotazione;
import java.util.List;

// Interfaccia DAO per la gestione della persistenza delle prenotazioni
public interface PrenotazioneDAO {

    // Salva una nuova prenotazione e restituisce l'ID univoco generato dalla persistenza
    int salva(Prenotazione prenotazione) throws DAOException;

    Prenotazione trovaPerId(int id) throws DAOException;

    List<Prenotazione> trovaPerProprietario(String proprietarioEmail) throws DAOException;

    List<Prenotazione> trovaPerStruttura(int strutturaId) throws DAOException;

    // Aggiorna stato (confermata/rifiutata) ed eventuale motivo di rifiuto della prenotazione
    void aggiorna(Prenotazione prenotazione) throws DAOException;
}