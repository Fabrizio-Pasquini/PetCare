package it.uniroma2.petcare.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * Rappresenta una notifica testuale destinata a un utente (Proprietario o Gestore).
 */
public class Notifica {

    private final int id;
    private final String destinatarioEmail;
    private final String messaggio;
    private final LocalDateTime dataOra;
    private boolean letta;

    /**
     * Costruttore corto (3 parametri): usato dai Controller quando si crea una NUOVA notifica.
     * Imposta automaticamente la data/ora attuale e lo stato "letta" su false,
     * delegando l'inizializzazione al costruttore completo tramite this(...).
     */
    public Notifica(int id, String destinatarioEmail, String messaggio) {
        this(id, destinatarioEmail, messaggio, LocalDateTime.now(ZoneId.systemDefault()), false);
    }

    /**
     * Costruttore completo (5 parametri): usato dai DAO quando si ricarica
     * una notifica già esistente dal database o dal file CSV, mantenendo
     * la sua data originale e lo stato di lettura salvato.
     */
    public Notifica(int id, String destinatarioEmail, String messaggio, LocalDateTime dataOra, boolean letta) {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email del destinatario non può essere vuota.");
        }
        if (messaggio == null || messaggio.trim().isEmpty()) {
            throw new IllegalArgumentException("Il messaggio della notifica non può essere vuoto.");
        }
        if (dataOra == null) {
            throw new IllegalArgumentException("La data e ora della notifica non possono essere null.");
        }

        this.id = id;
        this.destinatarioEmail = destinatarioEmail.trim().toLowerCase();
        this.messaggio = messaggio.trim();
        this.dataOra = dataOra;
        this.letta = letta;
    }

    /**
     * Chiamato quando l'utente apre la schermata della campanella per segnare l'avviso come letto.
     */
    public void segnaComeLetta() {
        this.letta = true;
    }

    public int getId() {
        return id;
    }

    public String getDestinatarioEmail() {
        return destinatarioEmail;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public LocalDateTime getDataOra() {
        return dataOra;
    }

    public boolean isLetta() {
        return letta;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Notifica notifica = (Notifica) o;
        return id == notifica.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}