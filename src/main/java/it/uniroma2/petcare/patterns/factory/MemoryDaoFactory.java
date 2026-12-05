package it.uniroma2.petcare.patterns.factory;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.dao.memory.AnimaleDaoMemory;
import it.uniroma2.petcare.dao.memory.NotificaDaoMemory;
import it.uniroma2.petcare.dao.memory.PrenotazioneDaoMemory;
import it.uniroma2.petcare.dao.memory.StrutturaDaoMemory;
import it.uniroma2.petcare.dao.memory.UtenteDaoMemory;

/**
 * Factory concreta che istanzia la famiglia di DAO in memoria.
 */
public class MemoryDaoFactory implements DaoAbstractFactory {

    @Override
    public UtenteDAO getUtenteDao() {
        return new UtenteDaoMemory();
    }

    @Override
    public AnimaleDAO getAnimaleDao() {
        return new AnimaleDaoMemory();
    }

    @Override
    public StrutturaDAO getStrutturaDao() {
        return new StrutturaDaoMemory();
    }

    @Override
    public NotificaDAO getNotificaDao() {
        return new NotificaDaoMemory();
    }

    @Override
    public PrenotazioneDAO getPrenotazioneDao() {
        return new PrenotazioneDaoMemory();
    }
}