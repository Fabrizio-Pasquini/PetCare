package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Notifica;
import java.util.List;

/*
 * Interfaccia DAO per salvare e recuperare gli avvisi della campanella.
 */
public interface NotificaDAO {

    // Salva una nuova notifica e restituisce l'ID univoco generato dalla persistenza
    int salva(Notifica notifica) throws DAOException;

    // Restituisce le notifiche destinate all'utente loggato
    List<Notifica> trovaPerDestinatario(String destinatarioEmail) throws DAOException;

    // Restituisce il numero di notifiche non ancora lette (utile per il pallino sulla campanella)
    int contaNonLette(String destinatarioEmail) throws DAOException;

    // Segna come lette tutte le notifiche di un utente quando apre la schermata
    void segnaTutteComeLette(String destinatarioEmail) throws DAOException;
}