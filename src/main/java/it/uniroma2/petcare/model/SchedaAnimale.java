package it.uniroma2.petcare.model;

import java.time.LocalDate;
import java.util.Objects;

public class SchedaAnimale {

    private final String sesso;
    private final LocalDate dataNascita;
    private final double peso;
    private final String microchip;

    public SchedaAnimale(String sesso, LocalDate dataNascita, double peso, String microchip) {
        if (sesso == null || sesso.trim().isEmpty()) {
            throw new IllegalArgumentException("Il sesso dell'animale non può essere vuoto.");
        }
        if (dataNascita == null || dataNascita.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La data di nascita non è valida.");
        }
        if (peso <= 0) {
            throw new IllegalArgumentException("Il peso deve essere maggiore di zero.");
        }

        this.sesso = sesso.trim();
        this.dataNascita = dataNascita;
        this.peso = peso;
        this.microchip = (microchip == null) ? "" : microchip.trim();
    }

    public String getSesso() {
        return sesso;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public double getPeso() {
        return peso;
    }

    public String getMicrochip() {
        return microchip;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SchedaAnimale that = (SchedaAnimale) o;
        return Double.compare(peso, that.peso) == 0
                && Objects.equals(sesso, that.sesso)
                && Objects.equals(dataNascita, that.dataNascita)
                && Objects.equals(microchip, that.microchip);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sesso, dataNascita, peso, microchip);
    }
}