package it.uniroma2.petcare.patterns.factory;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.dao.PrenotazioneDAO;
import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.dao.UtenteDAO;
import it.uniroma2.petcare.dao.csv.AnimaleDaoCsv;
import it.uniroma2.petcare.dao.csv.NotificaDaoCsv;
import it.uniroma2.petcare.dao.csv.PrenotazioneDaoCsv;
import it.uniroma2.petcare.dao.csv.StrutturaDaoCsv;
import it.uniroma2.petcare.dao.csv.UtenteDaoCsv;

/**
 * Factory concreta che istanzia la famiglia di DAO su file CSV.
 */
public class CsvDaoFactory implements DaoAbstractFactory {

    @Override
    public UtenteDAO getUtenteDao() {
        return new UtenteDaoCsv();
    }

    @Override
    public AnimaleDAO getAnimaleDao() {
        return new AnimaleDaoCsv();
    }

    @Override
    public StrutturaDAO getStrutturaDao() {
        return new StrutturaDaoCsv();
    }

    @Override
    public NotificaDAO getNotificaDao() {
        return new NotificaDaoCsv();
    }

    @Override
    public PrenotazioneDAO getPrenotazioneDao() {
        return new PrenotazioneDaoCsv();
    }
}