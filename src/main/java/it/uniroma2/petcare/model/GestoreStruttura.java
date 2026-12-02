package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoUtente;

public class GestoreStruttura extends Utente {
    public GestoreStruttura(String nome, String cognome, Indirizzo indirizzo, String telefono, String email, String password) {
        super(nome, cognome, indirizzo, telefono, email, password, TipoUtente.GESTORE_STRUTTURA);
    }
}
