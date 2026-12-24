package it.uniroma2.petcare.enums;

// Ciclo di vita di una prenotazione: parte in attesa e viene confermata o rifiutata dal gestore
public enum StatoPrenotazione {
    IN_ATTESA("In attesa"),
    CONFERMATA("Confermata"),
    RIFIUTATA("Rifiutata");

    private final String etichetta;

    StatoPrenotazione(String etichetta) {
        this.etichetta = etichetta;
    }

    // Restituisce il testo leggibile da mostrare in GUI e CLI
    public String getEtichetta() {
        return etichetta;
    }
}