package it.uniroma2.petcare.model;

import it.uniroma2.petcare.enums.TipoServizio;
import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Struttura {

    private final int id;
    private final String nome;
    private final Indirizzo indirizzo;
    private final int postiTotali;
    private final double tariffaGiornaliera;
    private final String gestoreEmail;
    private final Set<TipoServizio> serviziOfferti;

    public Struttura(int id, String nome, Indirizzo indirizzo, int postiTotali,
                     double tariffaGiornaliera, String gestoreEmail, Set<TipoServizio> serviziOfferti) {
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
        if (serviziOfferti == null || serviziOfferti.isEmpty()) {
            throw new IllegalArgumentException("La struttura deve offrire almeno un servizio.");
        }

        this.id = id;
        this.nome = nome.trim();
        this.indirizzo = indirizzo;
        this.postiTotali = postiTotali;
        this.tariffaGiornaliera = tariffaGiornaliera;
        this.gestoreEmail = gestoreEmail.trim().toLowerCase();
        this.serviziOfferti = EnumSet.copyOf(serviziOfferti);
    }

    public boolean offreServizio(TipoServizio servizio) {
        return servizio != null && serviziOfferti.contains(servizio);
    }

    public boolean haPostiDisponibili(LocalDate dataInizio, LocalDate dataFine, List<Prenotazione> prenotazioniAttive) {
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Intervallo di date non valido.");
        }
        for (LocalDate giorno = dataInizio; !giorno.isAfter(dataFine); giorno = giorno.plusDays(1)) {
            int occupati = 0;
            for (Prenotazione p : prenotazioniAttive) {
                if (!giorno.isBefore(p.getDataInizio()) && !giorno.isAfter(p.getDataFine())) {
                    occupati++;
                }
            }
            if (occupati >= postiTotali) {
                return false;
            }
        }
        return true;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Indirizzo getIndirizzo() { return indirizzo; }
    public String getCitta() { return indirizzo.getCitta(); }
    public String getVia() { return indirizzo.getVia(); }
    public String getIndirizzoCompleto() { return indirizzo.getIndirizzoCompleto(); }
    public int getPostiTotali() { return postiTotali; }
    public double getTariffaGiornaliera() { return tariffaGiornaliera; }
    public String getGestoreEmail() { return gestoreEmail; }

    public Set<TipoServizio> getServiziOfferti() {
        return Collections.unmodifiableSet(serviziOfferti);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Struttura struttura = (Struttura) o;
        return id == struttura.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}