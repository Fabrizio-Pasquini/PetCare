package it.uniroma2.petcare.dao;

import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.model.Animale;
import it.uniroma2.petcare.model.GestoreStruttura;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Proprietario;
import it.uniroma2.petcare.model.Struttura;
import it.uniroma2.petcare.model.Utente;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

// Fornisce i dati demo iniziali condivisi tra la persistenza in memoria e quella su file CSV.
// Centralizzarli qui evita duplicazioni e garantisce dati identici a petcare_schema.sql.
public final class DemoDataProvider {

    private static final String CITTA_ROMA = "Roma";
    private static final String EMAIL_PROPRIETARIO_1 = "proprietario1@petcare.it";
    private static final String EMAIL_PROPRIETARIO_2 = "proprietario2@petcare.it";
    private static final String EMAIL_GESTORE_1 = "gestore1@petcare.it";
    private static final String EMAIL_GESTORE_2 = "gestore2@petcare.it";

    // Hash SHA-256 condiviso degli utenti demo (nessuna password salvata in chiaro)
    private static final String HASH_UTENTI_DEMO = "5994471abb01112afcc18159f6cc74b4f511b99806da59b3caf5a9c173cacfc5";

    private DemoDataProvider() {
        // Classe di supporto non istanziabile
    }

    // Crea i 4 utenti demo: 2 proprietari di animali e 2 gestori di strutture
    public static List<Utente> creaUtentiDemo() {
        Utente p1 = new Proprietario(
                "Mario", "Rossi", new Indirizzo(CITTA_ROMA, "Via Roma 10"),
                "3331112222", EMAIL_PROPRIETARIO_1, HASH_UTENTI_DEMO
        );
        Utente p2 = new Proprietario(
                "Giulia", "Bianchi", new Indirizzo(CITTA_ROMA, "Via Milano 25"),
                "3332223333", EMAIL_PROPRIETARIO_2, HASH_UTENTI_DEMO
        );
        Utente g1 = new GestoreStruttura(
                "Luca", "Verdi", new Indirizzo(CITTA_ROMA, "Via Appia 50"),
                "3334445555", EMAIL_GESTORE_1, HASH_UTENTI_DEMO, "12345678901"
        );
        Utente g2 = new GestoreStruttura(
                "Sara", "Neri", new Indirizzo(CITTA_ROMA, "Via Tuscolana 88"),
                "3336667777", EMAIL_GESTORE_2, HASH_UTENTI_DEMO, "98765432109"
        );
        return List.of(p1, p2, g1, g2);
    }

    // Crea i 4 animali demo associati ai due proprietari
    public static List<Animale> creaAnimaliDemo() {
        Animale a1 = new Animale.Builder()
                .id(1)
                .nome("Fido")
                .tipoAnimale(TipoAnimale.CANE)
                .razza("Labrador Retriever")
                .sesso("Maschio")
                .dataNascita(LocalDate.of(2021, 5, 14))
                .peso(28.5)
                .microchip("380260000123456")
                .percorsoLibrettoPdf("libretti/fido_libretto.pdf")
                .proprietarioEmail(EMAIL_PROPRIETARIO_1)
                .build();

        Animale a2 = new Animale.Builder()
                .id(2)
                .nome("Micio")
                .tipoAnimale(TipoAnimale.GATTO)
                .razza("Europeo")
                .sesso("Maschio")
                .dataNascita(LocalDate.of(2022, 9, 3))
                .peso(4.2)
                .microchip("")
                .percorsoLibrettoPdf("libretti/micio_libretto.pdf")
                .proprietarioEmail(EMAIL_PROPRIETARIO_1)
                .build();

        Animale a3 = new Animale.Builder()
                .id(3)
                .nome("Luna")
                .tipoAnimale(TipoAnimale.CANE)
                .razza("Border Collie")
                .sesso("Femmina")
                .dataNascita(LocalDate.of(2020, 11, 20))
                .peso(18.0)
                .microchip("380260000654321")
                .percorsoLibrettoPdf("libretti/luna_libretto.pdf")
                .proprietarioEmail(EMAIL_PROPRIETARIO_2)
                .build();

        // Neve è volutamente priva di libretto sanitario PDF per testare il ramo bloccante in prenotazione
        Animale a4 = new Animale.Builder()
                .id(4)
                .nome("Neve")
                .tipoAnimale(TipoAnimale.CONIGLIO)
                .razza("Ariete Nano")
                .sesso("Femmina")
                .dataNascita(LocalDate.of(2023, 3, 10))
                .peso(1.6)
                .microchip(null)
                .percorsoLibrettoPdf(null)
                .proprietarioEmail(EMAIL_PROPRIETARIO_2)
                .build();

        return List.of(a1, a2, a3, a4);
    }

    // Crea le 4 strutture demo con i relativi servizi offerti e tipi di animali accettati
    public static List<Struttura> creaStruttureDemo() {
        Struttura s1 = new Struttura.Builder()
                .id(1)
                .nome("Pet Resort Villa Borghese")
                .indirizzo(new Indirizzo(CITTA_ROMA, "Via Veneto 88"))
                .tariffaGiornaliera(40.0)
                .postiTotali(10)
                .serviziOfferti(EnumSet.allOf(TipoServizio.class))
                .tipiAnimaliAccettati(EnumSet.allOf(TipoAnimale.class))
                .gestoreEmail(EMAIL_GESTORE_2)
                .build();

        Struttura s2 = new Struttura.Builder()
                .id(2)
                .nome("Oasi degli Animali")
                .indirizzo(new Indirizzo(CITTA_ROMA, "Via Appia Nuova 710"))
                .tariffaGiornaliera(20.0)
                .postiTotali(20)
                .serviziOfferti(EnumSet.of(TipoServizio.PENSIONE))
                .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.GATTO, TipoAnimale.CONIGLIO))
                .gestoreEmail(EMAIL_GESTORE_1)
                .build();

        Struttura s3 = new Struttura.Builder()
                .id(3)
                .nome("Clinica e Pensione San Francesco")
                .indirizzo(new Indirizzo("Monterotondo", "Via Salaria 112"))
                .tariffaGiornaliera(30.0)
                .postiTotali(8)
                .serviziOfferti(EnumSet.of(TipoServizio.VISITA_VETERINARIA, TipoServizio.PENSIONE, TipoServizio.FISIOTERAPIA))
                .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.CANE))
                .gestoreEmail(EMAIL_GESTORE_1)
                .build();

        Struttura s4 = new Struttura.Builder()
                .id(4)
                .nome("Clinica e Pensione San Marco")
                .indirizzo(new Indirizzo("Rieti", "Via Roma 58"))
                .tariffaGiornaliera(30.0)
                .postiTotali(8)
                .serviziOfferti(EnumSet.of(TipoServizio.VISITA_VETERINARIA, TipoServizio.PENSIONE, TipoServizio.FISIOTERAPIA))
                .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.CANE))
                .gestoreEmail(EMAIL_GESTORE_1)
                .build();

        return List.of(s1, s2, s3, s4);
    }
}
