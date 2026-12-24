package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoUtente;

// Rappresenta un gestore di strutture (pensioni, cliniche, toelettature); estende Utente aggiungendo la Partita IVA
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
}