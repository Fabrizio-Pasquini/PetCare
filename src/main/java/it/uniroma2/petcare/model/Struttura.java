package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.enums.TipoServizio;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

// Rappresenta una struttura (pensione, clinica, toelettatura, ecc.).
// Usa il pattern Builder per gestire gli 8 attributi rispettando il limite di parametri di SonarQube.
public class Struttura {

    private final int id;
    private final String nome;
    private final Indirizzo indirizzo;
    private final int postiTotali;
    private final double tariffaGiornaliera;
    private final String gestoreEmail;
    private final Set<TipoServizio> serviziOfferti;
    private final Set<TipoAnimale> tipiAnimaliAccettati;

    // Costruttore privato: la struttura si crea solo tramite Builder dopo la validazione
    private Struttura(Builder builder) {
        this.id = builder.id;
        this.nome = builder.nome.trim();
        this.indirizzo = builder.indirizzo;
        this.postiTotali = builder.postiTotali;
        this.tariffaGiornaliera = builder.tariffaGiornaliera;
        this.gestoreEmail = builder.gestoreEmail.trim().toLowerCase();
        // EnumSet.copyOf crea una copia difensiva interna non modificabile dall'esterno
        this.serviziOfferti = EnumSet.copyOf(builder.serviziOfferti);
        this.tipiAnimaliAccettati = EnumSet.copyOf(builder.tipiAnimaliAccettati);
    }

    // Builder interno per costruire e validare un'istanza di Struttura
    public static class Builder {
        private int id;
        private String nome;
        private Indirizzo indirizzo;
        private int postiTotali;
        private double tariffaGiornaliera;
        private String gestoreEmail;
        private Set<TipoServizio> serviziOfferti;
        private Set<TipoAnimale> tipiAnimaliAccettati;

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        public Builder indirizzo(Indirizzo indirizzo) {
            this.indirizzo = indirizzo;
            return this;
        }

        public Builder postiTotali(int postiTotali) {
            this.postiTotali = postiTotali;
            return this;
        }

        public Builder tariffaGiornaliera(double tariffaGiornaliera) {
            this.tariffaGiornaliera = tariffaGiornaliera;
            return this;
        }

        public Builder gestoreEmail(String gestoreEmail) {
            this.gestoreEmail = gestoreEmail;
            return this;
        }

        public Builder serviziOfferti(Set<TipoServizio> serviziOfferti) {
            this.serviziOfferti = serviziOfferti;
            return this;
        }

        public Builder tipiAnimaliAccettati(Set<TipoAnimale> tipiAnimaliAccettati) {
            this.tipiAnimaliAccettati = tipiAnimaliAccettati;
            return this;
        }

        // Valida tutti i campi obbligatori e verifica che i Set non contengano valori null
        public Struttura build() {
            if (id < 0) {
                throw new IllegalArgumentException("L'ID della struttura non può essere negativo.");
            }
            if (nome == null || nome.trim().isEmpty()) {
                throw new IllegalArgumentException("Il nome della struttura non può essere vuoto.");
            }
            if (indirizzo == null) {
                throw new IllegalArgumentException("L'indirizzo non può essere null.");
            }
            if (postiTotali <= 0) {
                throw new IllegalArgumentException("I posti totali devono essere maggiori di zero.");
            }
            if (tariffaGiornaliera < 0) {
                throw new IllegalArgumentException("La tariffa giornaliera non può essere negativa.");
            }
            if (gestoreEmail == null || gestoreEmail.trim().isEmpty()) {
                throw new IllegalArgumentException("L'email del gestore non può essere vuota.");
            }
            validaInsiemeNonVuoto(
                    serviziOfferti,
                    "La struttura deve offrire almeno un servizio.",
                    "I servizi offerti non possono contenere valori null."
            );
            validaInsiemeNonVuoto(
                    tipiAnimaliAccettati,
                    "La struttura deve accettare almeno un tipo di animale.",
                    "I tipi di animale accettati non possono contenere valori null."
            );
            return new Struttura(this);
        }

        // Controlla che un Set non sia null/vuoto e non contenga elementi null prima di EnumSet.copyOf
        private static <E> void validaInsiemeNonVuoto(Set<E> insieme, String messaggioVuoto, String messaggioNull) {
            if (insieme == null || insieme.isEmpty()) {
                throw new IllegalArgumentException(messaggioVuoto);
            }
            for (E elemento : insieme) {
                if (elemento == null) {
                    throw new IllegalArgumentException(messaggioNull);
                }
            }
        }
    }

    // Usati dal Controller per filtrare le strutture in base a servizio e tipo di animale
    public boolean offreServizio(TipoServizio servizio) {
        return servizio != null && serviziOfferti.contains(servizio);
    }

    public boolean accettaAnimale(TipoAnimale tipoAnimale) {
        return tipoAnimale != null && tipiAnimaliAccettati.contains(tipoAnimale);
    }

    // Verifica giorno per giorno che le prenotazioni attive di questa struttura non raggiungano la capienza massima
    public boolean haPostiDisponibili(LocalDate dataInizio, LocalDate dataFine, List<Prenotazione> prenotazioni) {
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Intervallo di date non valido.");
        }
        if (prenotazioni == null) {
            throw new IllegalArgumentException("La lista delle prenotazioni non può essere null.");
        }
        for (LocalDate giorno = dataInizio; !giorno.isAfter(dataFine); giorno = giorno.plusDays(1)) {
            if (contaPostiOccupati(giorno, prenotazioni) >= postiTotali) {
                return false;
            }
        }
        return true;
    }

    // Restituisce i giorni dell'intervallo [dataInizio, dataFine] in cui la struttura è già al completo
    public Set<LocalDate> getDateEsaurite(LocalDate dataInizio, LocalDate dataFine, List<Prenotazione> prenotazioni) {
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Intervallo di date non valido.");
        }
        if (prenotazioni == null) {
            throw new IllegalArgumentException("La lista delle prenotazioni non può essere null.");
        }
        Set<LocalDate> esaurite = new LinkedHashSet<>();
        for (LocalDate giorno = dataInizio; !giorno.isAfter(dataFine); giorno = giorno.plusDays(1)) {
            if (contaPostiOccupati(giorno, prenotazioni) >= postiTotali) {
                esaurite.add(giorno);
            }
        }
        return esaurite;
    }

    // Conta le prenotazioni attive appartenenti a questa struttura che coprono il giorno indicato
    private int contaPostiOccupati(LocalDate giorno, List<Prenotazione> prenotazioni) {
        int occupati = 0;
        for (Prenotazione p : prenotazioni) {
            if (p != null && p.isAttiva() && p.getStrutturaId() == this.id
                    && !giorno.isBefore(p.getDataInizio()) && !giorno.isAfter(p.getDataFine())) {
                occupati++;
            }
        }
        return occupati;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Indirizzo getIndirizzo() {
        return indirizzo;
    }

    public String getCitta() {
        return indirizzo.getCitta();
    }

    public String getVia() {
        return indirizzo.getVia();
    }

    public String getIndirizzoCompleto() {
        return indirizzo.getIndirizzoCompleto();
    }

    public int getPostiTotali() {
        return postiTotali;
    }

    public double getTariffaGiornaliera() {
        return tariffaGiornaliera;
    }

    public String getGestoreEmail() {
        return gestoreEmail;
    }

    // Restituiscono viste in sola lettura per proteggere i Set interni
    public Set<TipoServizio> getServiziOfferti() {
        return Collections.unmodifiableSet(serviziOfferti);
    }

    public Set<TipoAnimale> getTipiAnimaliAccettati() {
        return Collections.unmodifiableSet(tipiAnimaliAccettati);
    }

    // Due strutture persistite (id > 0) sono uguali se hanno lo stesso ID; istanze nuove (id == 0) solo per identità
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Struttura struttura = (Struttura) o;
        return id > 0 && id == struttura.id;
    }

    @Override
    public int hashCode() {
        return (id > 0) ? Objects.hash(id) : System.identityHashCode(this);
    }
}