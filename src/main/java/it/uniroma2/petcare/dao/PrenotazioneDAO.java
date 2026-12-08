package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Prenotazione;
import java.util.List;

/*
 * Interfaccia DAO per la gestione delle prenotazioni e del relativo diario giornaliero.
 */
public interface PrenotazioneDAO {

    void salva(Prenotazione prenotazione) throws DAOException;

    Prenotazione trovaPerId(int id) throws DAOException;

    List<Prenotazione> trovaPerProprietario(String proprietarioEmail) throws DAOException;

    List<Prenotazione> trovaPerStruttura(int strutturaId) throws DAOException;

    // Aggiorna stato (confermata/rifiutata), motivo del rifiuto e attività del diario
    void aggiorna(Prenotazione prenotazione) throws DAOException;
}