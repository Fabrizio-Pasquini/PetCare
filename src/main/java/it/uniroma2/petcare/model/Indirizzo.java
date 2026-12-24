package it.uniroma2.petcare.model;

import java.util.Objects;

// Value Object immutabile che rappresenta l'indirizzo di un utente o di una struttura
public class Indirizzo {

    private final String citta;
    private final String via;

    public Indirizzo(String citta, String via) {
        if (citta == null || citta.trim().isEmpty()) {
            throw new IllegalArgumentException("La città non può essere vuota.");
        }
        if (via == null || via.trim().isEmpty()) {
            throw new IllegalArgumentException("La via non può essere vuota.");
        }
        this.citta = citta.trim();
        this.via = via.trim();
    }

    public String getCitta() {
        return citta;
    }

    public String getVia() {
        return via;
    }

    // Formatta l'indirizzo come "Via, Città" per la stampa e per il calcolo distanze
    public String getIndirizzoCompleto() {
        return via + ", " + citta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Indirizzo indirizzo = (Indirizzo) o;
        return Objects.equals(citta, indirizzo.citta) && Objects.equals(via, indirizzo.via);
    }

    @Override
    public int hashCode() {
        return Objects.hash(citta, via);
    }
}