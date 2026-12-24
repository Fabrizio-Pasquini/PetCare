package it.uniroma2.petcare.exception;

// Eccezione lanciata quando una prenotazione viola una regola di dominio
// (es. servizio non offerto, posti esauriti, libretto mancante o stato non compatibile)
public class PrenotazioneNonValidaException extends Exception {

    public PrenotazioneNonValidaException(String message) {
        super(message);
    }
}