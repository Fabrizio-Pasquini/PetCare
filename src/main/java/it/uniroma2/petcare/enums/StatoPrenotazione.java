package it.uniroma2.petcare.enums;

public enum StatoPrenotazione {
    /** Stato della prenotazione: in attesa di conferma da parte del gestore. */
    IN_ATTESA("In attesa"),


    /** Stato della prenotazione: confermata dal gestore. */
    CONFERMATA("Confermata"),


    /** Stato della prenotazione: rifiutata dal gestore. */
    RIFIUTATA("Rifiutata"),


    /** Stato della prenotazione: annullata. */
    ANNULLATA("Annullata");


    private final String etichetta;


    StatoPrenotazione(String etichetta) {
        this.etichetta = etichetta;
    }


    /** Restituisce l'etichetta dello stato della prenotazione. */
    public String getEtichetta() {
        return etichetta;
    }
}