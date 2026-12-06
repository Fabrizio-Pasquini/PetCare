package it.uniroma2.petcare.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class AttivitaDiario {

    private final int id;
    private final LocalDate data;
    private final LocalTime ora;
    private final String titolo;
    private final String descrizione;

    public AttivitaDiario(int id, LocalDate data, LocalTime ora, String titolo, String descrizione) {
        if (data == null) {
            throw new IllegalArgumentException("La data dell'attività non può essere null.");
        }
        if (ora == null) {
            throw new IllegalArgumentException("L'ora dell'attività non può essere null.");
        }
        if (titolo == null || titolo.trim().isEmpty()) {
            throw new IllegalArgumentException("Il titolo dell'attività non può essere vuoto.");
        }

        this.id = id;
        this.data = data;
        this.ora = ora;
        this.titolo = titolo.trim();
        this.descrizione = (descrizione == null) ? "" : descrizione.trim();
    }

    public int getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getOra() {
        return ora;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AttivitaDiario that = (AttivitaDiario) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}