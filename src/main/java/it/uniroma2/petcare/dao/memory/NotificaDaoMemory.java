package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Notifica;
import java.util.ArrayList;
import java.util.List;

/*
 * Implementazione in memoria di NotificaDAO.
 * Si appoggia al Singleton MemoryDataStore per leggere e scrivere i dati.
 */
public class NotificaDaoMemory implements NotificaDAO {

    private final MemoryDataStore dataStore;

    public NotificaDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
    }

    @Override
    public void salva(Notifica notifica) throws DAOException {
        if (notifica == null) {
            throw new DAOException("Impossibile salvare una notifica null.");
        }
        Notifica daSalvare = notifica;
        if (notifica.getId() <= 0) {
            daSalvare = new Notifica(
                    dataStore.prossimoIdNotifica(),
                    notifica.getDestinatarioEmail(),
                    notifica.getMessaggio(),
                    notifica.getDataOra(),
                    notifica.isLetta()
            );
        }
        dataStore.salvaNotifica(daSalvare);
    }

    @Override
    public List<Notifica> trovaPerDestinatario(String destinatarioEmail) {
        List<Notifica> risultato = new ArrayList<>();
        if (destinatarioEmail == null) {
            return risultato;
        }
        String emailTarget = destinatarioEmail.trim().toLowerCase();
        for (Notifica n : dataStore.getTutteNotifiche().values()) {
            if (n.getDestinatarioEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(n);
            }
        }
        return risultato;
    }

    @Override
    public int contaNonLette(String destinatarioEmail) {
        if (destinatarioEmail == null) {
            return 0;
        }
        int conteggio = 0;
        String emailTarget = destinatarioEmail.trim().toLowerCase();
        for (Notifica n : dataStore.getTutteNotifiche().values()) {
            if (n.getDestinatarioEmail().equalsIgnoreCase(emailTarget) && !n.isLetta()) {
                conteggio++;
            }
        }
        return conteggio;
    }

    @Override
    public void segnaTutteComeLette(String destinatarioEmail) {
        if (destinatarioEmail == null) {
            return;
        }
        String emailTarget = destinatarioEmail.trim().toLowerCase();
        for (Notifica n : dataStore.getTutteNotifiche().values()) {
            if (n.getDestinatarioEmail().equalsIgnoreCase(emailTarget) && !n.isLetta()) {
                n.segnaComeLetta();
                dataStore.salvaNotifica(n);
            }
        }
    }
}