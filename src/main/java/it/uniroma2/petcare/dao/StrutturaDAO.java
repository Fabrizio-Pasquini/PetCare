package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Struttura;
import java.util.List;

/*
 * Interfaccia DAO per recuperare le strutture precaricate (pensioni, cliniche, ecc.).
 */
public interface StrutturaDAO {

    Struttura trovaPerId(int id) throws DAOException;

    List<Struttura> trovaPerGestore(String gestoreEmail) throws DAOException;

    // Usato dal proprietario per cercare e filtrare le strutture disponibili
    List<Struttura> trovaTutte() throws DAOException;
}