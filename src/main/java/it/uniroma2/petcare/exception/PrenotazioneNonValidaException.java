package it.uniroma2.petcare.exception;

/*
 * Eccezione lanciata quando una prenotazione viola una regola di dominio.
 * Esempi: servizio non offerto dalla struttura, stato non compatibile con
 * conferma/rifiuto, oppure tentativo di usare il diario prima della conferma.
 */
public class PrenotazioneNonValidaException extends Exception {

    public PrenotazioneNonValidaException(String message) {
        super(message);
    }
}