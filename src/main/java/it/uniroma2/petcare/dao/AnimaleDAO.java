package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Animale;
import java.util.List;

/*
 * Interfaccia DAO per recuperare gli animali precaricati.
 */
public interface AnimaleDAO {

    Animale trovaPerId(int id) throws DAOException;

    // Restituisce tutti gli animali registrati da uno specifico proprietario
    List<Animale> trovaPerProprietario(String proprietarioEmail) throws DAOException;
}