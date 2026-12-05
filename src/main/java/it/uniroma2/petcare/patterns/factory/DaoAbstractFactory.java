package it.uniroma2.petcare.patterns.factory;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.dao.UtenteDAO;

/**
 * Interfaccia del pattern Abstract Factory (GoF) per la creazione dei DAO.
 *
 * Definisce i metodi per istanziare una famiglia completa di DAO coerenti tra loro
 * (Memory, CSV oppure MySQL) nascondendo le classi concrete al resto dell'applicazione.
 */
public interface DaoAbstractFactory {

    UtenteDAO getUtenteDao();

    AnimaleDAO getAnimaleDao();

    StrutturaDAO getStrutturaDao();

    NotificaDAO getNotificaDao();

    PrenotazioneDAO getPrenotazioneDao();
}