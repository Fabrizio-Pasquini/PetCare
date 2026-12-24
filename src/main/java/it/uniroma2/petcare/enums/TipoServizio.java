package it.uniroma2.petcare.enums;

// Servizi prenotabili presso le strutture: solo la pensione copre più giorni, gli altri sono giornalieri
public enum TipoServizio {
    VISITA_VETERINARIA(false),
    PENSIONE(true),
    TOELETTATURA(false),
    FISIOTERAPIA(false);

    private final boolean multiGiorno;

    TipoServizio(boolean multiGiorno) {
        this.multiGiorno = multiGiorno;
    }

    // Restituisce true se il servizio può coprire un intervallo di più giorni (es. pensione)
    public boolean isMultiGiorno() {
        return multiGiorno;
    }
}