package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoAnimale;
import java.time.LocalDate;
import java.util.Objects;

public class Animale {

    private final int id;
    private final String nome;
    private final TipoAnimale tipoAnimale;
    private final String razza;
    private final String sesso;
    private final LocalDate dataNascita;
    private final double peso;
    private final String microchip;
    private final String percorsoLibrettoPdf;
    private final String proprietarioEmail;

    private Animale(Builder builder) {
        this.id = builder.id;
        this.nome = builder.nome.trim();
        this.tipoAnimale = builder.tipoAnimale;
        this.razza = builder.razza.trim();
        this.sesso = builder.sesso.trim();
        this.dataNascita = builder.dataNascita;
        this.peso = builder.peso;
        this.microchip = (builder.microchip == null) ? "" : builder.microchip.trim();
        this.percorsoLibrettoPdf = builder.percorsoLibrettoPdf.trim();
        this.proprietarioEmail = builder.proprietarioEmail.trim().toLowerCase();
    }

    public static class Builder {
        private int id;
        private String nome;
        private TipoAnimale tipoAnimale;
        private String razza;
        private String sesso;
        private LocalDate dataNascita;
        private double peso;
        private String microchip;
        private String percorsoLibrettoPdf;
        private String proprietarioEmail;

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public Builder tipoAnimale(TipoAnimale tipoAnimale) {
            this.tipoAnimale = tipoAnimale;
            return this;
        }

        public Builder razza(String razza) {
            this.razza = razza;
            return this;
        }

        public Builder sesso(String sesso) {
            this.sesso = sesso;
            return this;
        }

        public Builder dataNascita(LocalDate dataNascita) {
            this.dataNascita = dataNascita;
            return this;
        }

        public Builder peso(double peso) {
            this.peso = peso;
            return this;
        }

        public Builder microchip(String microchip) {
            this.microchip = microchip;
            return this;
        }

        public Builder percorsoLibrettoPdf(String percorsoLibrettoPdf) {
            this.percorsoLibrettoPdf = percorsoLibrettoPdf;
            return this;
        }

        public Builder proprietarioEmail(String proprietarioEmail) {
            this.proprietarioEmail = proprietarioEmail;
            return this;
        }

        public Animale build() {
            if (nome == null || nome.trim().isEmpty()) {
                throw new IllegalArgumentException("Il nome dell'animale non può essere vuoto.");
            }
            if (tipoAnimale == null) {
                throw new IllegalArgumentException("Il tipo di animale non può essere null.");
            }
            if (razza == null || razza.trim().isEmpty()) {
                throw new IllegalArgumentException("La razza non può essere vuota.");
            }
            if (sesso == null || sesso.trim().isEmpty()) {
                throw new IllegalArgumentException("Il sesso non può essere vuoto.");
            }
            if (dataNascita == null || dataNascita.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("La data di nascita non è valida.");
            }
            if (peso <= 0) {
                throw new IllegalArgumentException("Il peso deve essere maggiore di zero.");
            }
            if (percorsoLibrettoPdf == null || !percorsoLibrettoPdf.trim().toLowerCase().endsWith(".pdf")) {
                throw new IllegalArgumentException("Il libretto sanitario deve essere un file PDF valido (.pdf).");
            }
            if (proprietarioEmail == null || proprietarioEmail.trim().isEmpty()) {
                throw new IllegalArgumentException("L'email del proprietario non può essere vuota.");
            }
            return new Animale(this);
        }
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public TipoAnimale getTipoAnimale() {
        return tipoAnimale;
    }

    public String getRazza() {
        return razza;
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

    public String getPercorsoLibrettoPdf() {
        return percorsoLibrettoPdf;
    }

    public String getProprietarioEmail() {
        return proprietarioEmail;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Animale animale = (Animale) o;
        return id == animale.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}