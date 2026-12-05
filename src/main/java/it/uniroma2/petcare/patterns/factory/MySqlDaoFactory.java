package it.uniroma2.petcare.patterns.factory;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.dao.mysql.AnimaleDaoMySql;
import it.uniroma2.petcare.dao.mysql.NotificaDaoMySql;
import it.uniroma2.petcare.dao.mysql.PrenotazioneDaoMySql;
import it.uniroma2.petcare.dao.mysql.StrutturaDaoMySql;
import it.uniroma2.petcare.dao.mysql.UtenteDaoMySql;

/**
 * Factory concreta che istanzia la famiglia di DAO su database relazionale MySQL.
 */
public class MySqlDaoFactory implements DaoAbstractFactory {

    @Override
    public UtenteDAO getUtenteDao() {
        return new UtenteDaoMySql();
    }

    @Override
    public AnimaleDAO getAnimaleDao() {
        return new AnimaleDaoMySql();
    }

    @Override
    public StrutturaDAO getStrutturaDao() {
        return new StrutturaDaoMySql();
    }

    @Override
    public NotificaDAO getNotificaDao() {
        return new NotificaDaoMySql();
    }

    @Override
    public PrenotazioneDAO getPrenotazioneDao() {
        return new PrenotazioneDaoMySql();
    }
}