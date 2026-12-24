package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.StatoPrenotazione;
import it.uniroma2.petcare.enums.TipoServizio;
import java.time.LocalDate;
import java.util.Objects;

// Rappresenta una prenotazione effettuata da un proprietario per un proprio animale presso una struttura
public class Prenotazione {

    private final int id;
    private final String proprietarioEmail;
    private final int animaleId;
    private final int strutturaId;
    private final TipoServizio servizio;
    private final LocalDate dataInizio;
    private final LocalDate dataFine;

    private StatoPrenotazione stato;
    private String motivoRifiuto;

    public Prenotazione(int id, String proprietarioEmail, int animaleId, int strutturaId,
                        TipoServizio servizio, LocalDate dataInizio, LocalDate dataFine) {
        if (id < 0) {
            throw new IllegalArgumentException("L'ID della prenotazione non può essere negativo.");
        }
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email del proprietario non può essere vuota.");
        }
        if (animaleId <= 0) {
            throw new IllegalArgumentException("L'ID dell'animale deve essere positivo.");
        }
        if (strutturaId <= 0) {
            throw new IllegalArgumentException("L'ID della struttura deve essere positivo.");
        }
        if (servizio == null) {
            throw new IllegalArgumentException("Il servizio scelto non può essere null.");
        }
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Intervallo di date non valido.");
        }

        this.id = id;
        this.proprietarioEmail = proprietarioEmail.trim().toLowerCase();
        this.animaleId = animaleId;
        this.strutturaId = strutturaId;
        this.servizio = servizio;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.stato = StatoPrenotazione.IN_ATTESA;
        this.motivoRifiuto = null;
    }

    // Conferma la prenotazione (da IN_ATTESA a CONFERMATA), abilitando il diario
    public void conferma() {
        if (this.stato != StatoPrenotazione.IN_ATTESA) {
            throw new IllegalStateException("Solo una prenotazione in attesa può essere confermata.");
        }
        this.stato = StatoPrenotazione.CONFERMATA;
    }

    // Rifiuta la prenotazione salvando il motivo (il diario resta disabilitato)
    public void rifiuta(String motivo) {
        if (this.stato != StatoPrenotazione.IN_ATTESA) {
            throw new IllegalStateException("Solo una prenotazione in attesa può essere rifiutata.");
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("Devi inserire un motivo per il rifiuto.");
        }
        this.stato = StatoPrenotazione.RIFIUTATA;
        this.motivoRifiuto = motivo.trim();
    }

    // Usato dai DAO per ricostruire stato e motivo di rifiuto rispettando sempre le invarianti di dominio
    public void ripristinaStato(StatoPrenotazione stato, String motivoRifiuto) {
        if (stato == null) {
            throw new IllegalArgumentException("Lo stato della prenotazione non può essere null.");
        }
        boolean motivoPresente = motivoRifiuto != null && !motivoRifiuto.trim().isEmpty();
        if (stato == StatoPrenotazione.RIFIUTATA && !motivoPresente) {
            throw new IllegalArgumentException("Una prenotazione rifiutata deve avere un motivo di rifiuto.");
        }
        if (stato != StatoPrenotazione.RIFIUTATA && motivoPresente) {
            throw new IllegalArgumentException("Solo una prenotazione rifiutata può avere un motivo di rifiuto.");
        }
        this.stato = stato;
        this.motivoRifiuto = motivoPresente ? motivoRifiuto.trim() : null;
    }

    // Una prenotazione occupa un posto se è ancora in attesa oppure già confermata
    public boolean isAttiva() {
        return this.stato == StatoPrenotazione.IN_ATTESA || this.stato == StatoPrenotazione.CONFERMATA;
    }

    // Il diario risulta abilitato solo quando il gestore ha confermato la prenotazione
    public boolean isDiarioAbilitato() {
        return this.stato == StatoPrenotazione.CONFERMATA;
    }

    // Verifica se il periodo della prenotazione si sovrappone almeno in un giorno a quello indicato
    public boolean siSovrapponeA(LocalDate inizio, LocalDate fine) {
        if (inizio == null || fine == null || fine.isBefore(inizio)) {
            throw new IllegalArgumentException("Intervallo di date non valido.");
        }
        return !this.dataFine.isBefore(inizio) && !this.dataInizio.isAfter(fine);
    }

    public int getId() {
        return id;
    }

    public String getProprietarioEmail() {
        return proprietarioEmail;
    }

    public int getAnimaleId() {
        return animaleId;
    }

    public int getStrutturaId() {
        return strutturaId;
    }

    public TipoServizio getServizio() {
        return servizio;
    }

    public LocalDate getDataInizio() {
        return dataInizio;
    }

    public LocalDate getDataFine() {
        return dataFine;
    }

    public StatoPrenotazione getStato() {
        return stato;
    }

    public String getMotivoRifiuto() {
        return motivoRifiuto;
    }

    // Due prenotazioni persistite (id > 0) sono uguali se hanno lo stesso ID; istanze nuove (id == 0) solo per identità
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Prenotazione that = (Prenotazione) o;
        return id > 0 && id == that.id;
    }

    @Override
    public int hashCode() {
        return (id > 0) ? Objects.hash(id) : System.identityHashCode(this);
    }
}