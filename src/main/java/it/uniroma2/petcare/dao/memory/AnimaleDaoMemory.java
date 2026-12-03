package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.AnimaleDAO;
import it.uniroma2.petcare.enums.TipoAnimale;
import it.uniroma2.petcare.model.Animale;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * Implementazione in memoria di AnimaleDAO per la modalità Demo.
 * Precarica alcuni animali fittizi se l'archivio in memoria è vuoto.
 */
public class AnimaleDaoMemory implements AnimaleDAO {

    private final MemoryDataStore dataStore;

    public AnimaleDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
        inizializzaAnimaliDemo();
    }

    private void inizializzaAnimaliDemo() {
        if (!dataStore.getTuttiAnimali().isEmpty()) {
            return;
        }

        Animale a1 = new Animale.Builder()
                .id(dataStore.prossimoIdAnimale())
                .nome("Fido")
                .tipoAnimale(TipoAnimale.CANE)
                .razza("Labrador Retriever")
                .sesso("Maschio")
                .dataNascita(LocalDate.of(2021, 5, 14))
                .peso(28.5)
                .microchip("380260000123456")
                .percorsoLibrettoPdf("libretti/fido_libretto.pdf")
                .proprietarioEmail("proprietario1@petcare.it")
                .build();

        Animale a2 = new Animale.Builder()
                .id(dataStore.prossimoIdAnimale())
                .nome("Micio")
                .tipoAnimale(TipoAnimale.GATTO)
                .razza("Europeo")
                .sesso("Maschio")
                .dataNascita(LocalDate.of(2022, 9, 3))
                .peso(4.2)
                .microchip("")
                .percorsoLibrettoPdf("libretti/micio_libretto.pdf")
                .proprietarioEmail("proprietario1@petcare.it")
                .build();

        Animale a3 = new Animale.Builder()
                .id(dataStore.prossimoIdAnimale())
                .nome("Luna")
                .tipoAnimale(TipoAnimale.CANE)
                .razza("Border Collie")
                .sesso("Femmina")
                .dataNascita(LocalDate.of(2020, 11, 20))
                .peso(18.0)
                .microchip("380260000654321")
                .percorsoLibrettoPdf("libretti/luna_libretto.pdf")
                .proprietarioEmail("proprietario2@petcare.it")
                .build();

        Animale a4 = new Animale.Builder()
                .id(dataStore.prossimoIdAnimale())
                .nome("Neve")
                .tipoAnimale(TipoAnimale.CONIGLIO)
                .razza("Ariete Nano")
                .sesso("Femmina")
                .dataNascita(LocalDate.of(2023, 3, 10))
                .peso(1.6)
                .microchip(null)
                .percorsoLibrettoPdf("libretti/neve_libretto.pdf")
                .proprietarioEmail("proprietario2@petcare.it")
                .build();

        dataStore.salvaAnimale(a1);
        dataStore.salvaAnimale(a2);
        dataStore.salvaAnimale(a3);
        dataStore.salvaAnimale(a4);
    }

    @Override
    public Animale trovaPerId(int id) {
        return dataStore.getAnimale(id);
    }

    @Override
    public List<Animale> trovaPerProprietario(String proprietarioEmail) {
        List<Animale> risultato = new ArrayList<>();
        if (proprietarioEmail == null) {
            return risultato;
        }
        String emailTarget = proprietarioEmail.trim().toLowerCase();
        for (Animale a : dataStore.getTuttiAnimali().values()) {
            if (a.getProprietarioEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(a);
            }
        }
        return risultato;
    }
}