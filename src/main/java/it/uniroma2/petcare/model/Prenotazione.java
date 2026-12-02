package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.StatoPrenotazione;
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
    private final LocalDate dataInizio;
    private final LocalDate dataFine;

    private StatoPrenotazione stato;
    private String motivoRifiuto;
    private final List<String> diarioAttivita;

    public Prenotazione(int id, String proprietarioEmail, int animaleId, int strutturaId,
                        LocalDate dataInizio, LocalDate dataFine) {
        if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email del proprietario non può essere vuota.");
        }
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Intervallo di date non valido.");
        }

        this.id = id;
        this.proprietarioEmail = proprietarioEmail.trim().toLowerCase();
        this.animaleId = animaleId;
        this.strutturaId = strutturaId;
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

    public void aggiungiAttivitaDiario(String attivita) {
        if (!isDiarioAbilitato()) {
            throw new IllegalStateException("Il diario è attivo solo per prenotazioni confermate.");
        }
        if (attivita == null || attivita.trim().isEmpty()) {
            throw new IllegalArgumentException("L'attività del diario non può essere vuota.");
        }
        this.diarioAttivita.add(attivita.trim());
    }

    public void ripristinaStato(StatoPrenotazione stato, String motivoRifiuto, List<String> diario) {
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

    public List<String> getDiarioAttivita() {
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