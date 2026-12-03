package it.uniroma2.petcare.exception;

/*
 * Eccezione lanciata per problemi legati all'accesso, alla registrazione o ai permessi.
 * Copre casi come credenziali errate, email già esistente, sessione scaduta
 * o tentativo di eseguire un'operazione non consentita per il proprio ruolo.
 */
public class SessioneUtenteException extends Exception {

    public SessioneUtenteException(String message) {
        super(message);
    }

    // Utile se l'errore di sessione dipende da una causa sottostante
    public SessioneUtenteException(String message, Throwable cause) {
        super(message, cause);
    }
}