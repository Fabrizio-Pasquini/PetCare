package it.uniroma2.petcare.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

// Rappresenta una notifica testuale destinata a un utente (Proprietario o Gestore)
public class Notifica {

    private final int id;
    private final String destinatarioEmail;
    private final String messaggio;
    private final LocalDateTime dataOra;
    private boolean letta;

    // Usato dai Controller per creare una nuova notifica (imposta data/ora corrente e letta = false)
    public Notifica(int id, String destinatarioEmail, String messaggio) {
        this(id, destinatarioEmail, messaggio, LocalDateTime.now(ZoneId.systemDefault()), false);
    }

    // Usato dai DAO per ricostruire una notifica dalla persistenza mantenendo data originale e stato di lettura
    public Notifica(int id, String destinatarioEmail, String messaggio, LocalDateTime dataOra, boolean letta) {
        if (id < 0) {
            throw new IllegalArgumentException("L'ID della notifica non può essere negativo.");
        }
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

    // Segna l'avviso come letto quando l'utente apre la schermata della campanella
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

    // Due notifiche persistite (id > 0) sono uguali se hanno lo stesso ID; istanze nuove (id == 0) solo per identità
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Notifica notifica = (Notifica) o;
        return id > 0 && id == notifica.id;
    }

    @Override
    public int hashCode() {
        return (id > 0) ? Objects.hash(id) : System.identityHashCode(this);
    }
}