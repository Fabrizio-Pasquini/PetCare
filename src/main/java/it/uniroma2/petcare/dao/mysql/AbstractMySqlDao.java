package it.uniroma2.petcare.dao.mysql;

import java.util.logging.Logger;

// Classe base condivisa dai DAO MySQL che fornisce il logger specifico per ogni sottoclasse
public abstract class AbstractMySqlDao {

    protected final Logger logger;

    protected AbstractMySqlDao() {
        this.logger = Logger.getLogger(this.getClass().getName());
    }
}
