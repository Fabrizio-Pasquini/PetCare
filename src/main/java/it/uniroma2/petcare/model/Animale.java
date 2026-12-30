package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoAnimale;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

// Rappresenta un animale domestico registrato da un proprietario.
// Usa il pattern Builder per gestire i 10 attributi in modo leggibile senza superare il limite di parametri di SonarQube.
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

    // Costruttore privato: un Animale si crea solo tramite Builder dopo la validazione dei campi
    private Animale(Builder builder) {
        this.id = builder.id;
        this.nome = builder.nome.trim();
        this.tipoAnimale = builder.tipoAnimale;
        this.razza = builder.razza.trim();
        this.sesso = builder.sesso.trim();
        this.dataNascita = builder.dataNascita;
        this.peso = builder.peso;
        // Microchip e libretto sono facoltativi sul profilo (il libretto diventa obbligatorio solo in prenotazione)
        this.microchip = (builder.microchip == null) ? "" : builder.microchip.trim();
        this.percorsoLibrettoPdf = (builder.percorsoLibrettoPdf == null) ? "" : builder.percorsoLibrettoPdf.trim();
        this.proprietarioEmail = builder.proprietarioEmail.trim().toLowerCase();
    }

    // Builder interno per costruire e validare un'istanza di Animale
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

        // Controlla i campi obbligatori e, se il libretto è stato fornito, verifica che sia un file .pdf
        public Animale build() {
            if (id < 0) {
                throw new IllegalArgumentException("L'ID dell'animale non può essere negativo.");
            }
            validaTestoObbligatorio(nome, "Il nome dell'animale non può essere vuoto.");
            if (tipoAnimale == null) {
                throw new IllegalArgumentException("Il tipo di animale non può essere null.");
            }
            validaTestoObbligatorio(razza, "La razza non può essere vuota.");
            validaTestoObbligatorio(sesso, "Il sesso non può essere vuoto.");
            if (dataNascita == null || dataNascita.isAfter(LocalDate.now(ZoneId.systemDefault()))) {
                throw new IllegalArgumentException("La data di nascita non è valida.");
            }
            if (peso <= 0) {
                throw new IllegalArgumentException("Il peso deve essere maggiore di zero.");
            }
            if (percorsoLibrettoPdf != null && !percorsoLibrettoPdf.trim().isEmpty()
                    && !percorsoLibrettoPdf.trim().toLowerCase().endsWith(".pdf")) {
                throw new IllegalArgumentException("Il libretto sanitario deve essere un file PDF valido (.pdf).");
            }
            validaTestoObbligatorio(proprietarioEmail, "L'email del proprietario non può essere vuota.");
            return new Animale(this);
        }

        // Validazione interna per campi di testo obbligatori, lancia IllegalArgumentException se non validi
        private static void validaTestoObbligatorio(String valore, String messaggio) {
            if (valore == null || valore.trim().isEmpty()) {
                throw new IllegalArgumentException(messaggio);
            }
        }
    }

    // Restituisce true se sul profilo dell'animale è presente un libretto sanitario PDF
    public boolean hasLibrettoSanitario() {
        return !percorsoLibrettoPdf.isEmpty();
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

    // Due animali persistiti (id > 0) sono uguali se hanno lo stesso ID; istanze nuove (id == 0) solo per identità
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Animale animale = (Animale) o;
        return id > 0 && id == animale.id;
    }

    @Override
    public int hashCode() {
        return (id > 0) ? Objects.hash(id) : System.identityHashCode(this);
    }
}