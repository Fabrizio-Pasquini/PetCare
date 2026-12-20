package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoUtente;

import java.util.Objects;

/*
 * Rappresenta un gestore di strutture (pensioni, cliniche, toelettature).
 * Estende Utente aggiungendo la Partita IVA.
 */
public class GestoreStruttura extends Utente {

    private final String partitaIva;

    public GestoreStruttura(String nome, String cognome, Indirizzo indirizzo, String telefono,
                            String email, String password, String partitaIva) {
        super(nome, cognome, indirizzo, telefono, email, password, TipoUtente.GESTORE_STRUTTURA);

        if (partitaIva == null || !partitaIva.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("La Partita IVA deve contenere esattamente 11 cifre numeriche.");
        }
        this.partitaIva = partitaIva.trim();
    }

    public String getPartitaIva() {
        return partitaIva;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        GestoreStruttura that = (GestoreStruttura) o;
        return Objects.equals(partitaIva, that.partitaIva);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), partitaIva);
    }
}