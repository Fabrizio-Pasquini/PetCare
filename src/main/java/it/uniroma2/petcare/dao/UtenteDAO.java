package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Utente;

/*
 * Interfaccia DAO per la gestione della persistenza degli utenti (Proprietari e Gestori).
 */
public interface UtenteDAO {

    // Restituisce l'utente corrispondente all'email, oppure null se non esiste
    Utente trovaPerEmail(String email) throws DAOException;

}