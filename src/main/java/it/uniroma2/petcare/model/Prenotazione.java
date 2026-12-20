package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.StatoPrenotazione;
import it.uniroma2.petcare.enums.TipoServizio;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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
    private final List<AttivitaDiario> diarioAttivita;

    public Prenotazione(int id, String proprietarioEmail, int animaleId, int strutturaId,
                        TipoServizio servizio, LocalDate dataInizio, LocalDate dataFine) {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email del proprietario non può essere vuota.");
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
        this.diarioAttivita = new ArrayList<>();
    }

    public void conferma() {
        if (this.stato != StatoPrenotazione.IN_ATTESA) {
            throw new IllegalStateException("Solo una prenotazione in attesa può essere confermata.");
        }
        this.stato = StatoPrenotazione.CONFERMATA;
    }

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

    public void aggiungiAttivitaDiario(AttivitaDiario attivita) {
        if (!isDiarioAbilitato()) {
            throw new IllegalStateException("Il diario è attivo solo per prenotazioni confermate.");
        }
        if (attivita == null) {
            throw new IllegalArgumentException("L'attività del diario non può essere null.");
        }
        this.diarioAttivita.add(attivita);
    }

    public boolean rimuoviAttivitaDiario(int attivitaId) {
        if (!isDiarioAbilitato()) {
            throw new IllegalStateException("Il diario è attivo solo per prenotazioni confermate.");
        }
        for (int i = 0; i < this.diarioAttivita.size(); i++) {
            if (this.diarioAttivita.get(i).getId() == attivitaId) {
                this.diarioAttivita.remove(i);
                return true;
            }
        }
        return false;
    }

    public void ripristinaStato(StatoPrenotazione stato, String motivoRifiuto, List<AttivitaDiario> diario) {
        if (stato != null) {
            this.stato = stato;
        }
        this.motivoRifiuto = motivoRifiuto;
        this.diarioAttivita.clear();
        if (diario != null) {
            this.diarioAttivita.addAll(diario);
        }
    }

    public boolean isAttiva() {
        return this.stato == StatoPrenotazione.IN_ATTESA || this.stato == StatoPrenotazione.CONFERMATA;
    }

    public boolean isDiarioAbilitato() {
        return this.stato == StatoPrenotazione.CONFERMATA;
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

    public List<AttivitaDiario> getDiarioAttivita() {
        return Collections.unmodifiableList(diarioAttivita);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Prenotazione that = (Prenotazione) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}