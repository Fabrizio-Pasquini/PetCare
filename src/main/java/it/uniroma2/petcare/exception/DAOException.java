package it.uniroma2.petcare.exception;

/*
 * Eccezione dedicata agli errori del livello di persistenza (MySQL, CSV o memoria).
 * Permette ai Controller di gestire in modo uniforme i fallimenti di lettura/scrittura
 * senza dipendere dalle eccezioni tecniche specifiche (come SQLException o IOException).
 */
public class DAOException extends Exception {

    public DAOException() {
        super();
    }

    public DAOException(String message) {
        super(message);
    }

    // Incapsula l'eccezione originale di basso livello per non perdere i dettagli nei log
    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }
}