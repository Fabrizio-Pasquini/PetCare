package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.StrutturaDAO;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.enums.TipoServizio;
import it.uniroma2.petcare.model.Indirizzo;
import it.uniroma2.petcare.model.Struttura;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/*
 * Implementazione in memoria di StrutturaDAO per la modalità Demo.
 * Precarica le strutture fisse se l'archivio in memoria è vuoto.
 * Si appoggia al Singleton MemoryDataStore per leggere e scrivere i dati.
 */
public class StrutturaDaoMemory implements StrutturaDAO {
    private static final String EMAIL_GESTORE_1 = "gestore1@petcare.it";
    private static final String EMAIL_GESTORE_2 = "gestore2@petcare.it";
    private final MemoryDataStore dataStore;

    public StrutturaDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
        inizializzaStruttureDemo();
    }

    private void inizializzaStruttureDemo() {
        if (!dataStore.getTutteStrutture().isEmpty()) {
            return;
        }


        Struttura s1 = new Struttura.Builder()
                .id(dataStore.prossimoIdStruttura())
                .nome("Pet Resort Villa Borghese")
                .indirizzo(new Indirizzo("Roma", "Via Veneto 88"))
                .tariffaGiornaliera(40.0)
                .postiTotali(10)
                .serviziOfferti(EnumSet.allOf(TipoServizio.class))
                .tipiAnimaliAccettati(EnumSet.allOf(TipoAnimale.class))
                .gestoreEmail(EMAIL_GESTORE_2)
                .build();

        Struttura s2 = new Struttura.Builder()
                .id(dataStore.prossimoIdStruttura())
                .nome("Oasi degli Animali")
                .indirizzo(new Indirizzo("Roma", "Via Appia Nuova 710"))
                .tariffaGiornaliera(20.0)
                .postiTotali(20)
                .serviziOfferti(EnumSet.of(TipoServizio.PENSIONE))
                .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.GATTO, TipoAnimale.CONIGLIO))
                .gestoreEmail(EMAIL_GESTORE_1)
                .build();


        Struttura s3 = new Struttura.Builder()
                .id(dataStore.prossimoIdStruttura())
                .nome("Clinica e Pensione San Francesco")
                .indirizzo(new Indirizzo("Monterotondo", "Via Salaria 112"))
                .tariffaGiornaliera(30.0)
                .postiTotali(8)
                .serviziOfferti(EnumSet.of(TipoServizio.VISITA_VETERINARIA, TipoServizio.PENSIONE, TipoServizio.FISIOTERAPIA))
                .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.CANE))
                .gestoreEmail(EMAIL_GESTORE_1)
                .build();

        Struttura s4 = new Struttura.Builder()
                .id(dataStore.prossimoIdStruttura())
                .nome("Clinica e Pensione San Marco")
                .indirizzo(new Indirizzo("Rieti", "Via Roma 58"))
                .tariffaGiornaliera(30.0)
                .postiTotali(8)
                .serviziOfferti(EnumSet.of(TipoServizio.VISITA_VETERINARIA, TipoServizio.PENSIONE, TipoServizio.FISIOTERAPIA))
                .tipiAnimaliAccettati(EnumSet.of(TipoAnimale.CANE))
                .gestoreEmail(EMAIL_GESTORE_1)
                .build();

        dataStore.salvaStruttura(s1);
        dataStore.salvaStruttura(s2);
        dataStore.salvaStruttura(s3);
        dataStore.salvaStruttura(s4);
    }

    @Override
    public Struttura trovaPerId(int id) {
        return dataStore.getStruttura(id);
    }

    @Override
    public List<Struttura> trovaPerGestore(String gestoreEmail) {
        List<Struttura> risultato = new ArrayList<>();
        if (gestoreEmail == null) {
            return risultato;
        }
        String emailTarget = gestoreEmail.trim().toLowerCase();
        for (Struttura s : dataStore.getTutteStrutture().values()) {
            if (s.getGestoreEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(s);
            }
        }
        return risultato;
    }

    @Override
    public List<Struttura> trovaTutte() {
        return new ArrayList<>(dataStore.getTutteStrutture().values());
    }
}