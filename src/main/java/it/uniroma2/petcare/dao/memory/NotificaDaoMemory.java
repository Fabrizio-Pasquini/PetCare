package it.uniroma2.petcare.dao.memory;

import it.uniroma2.petcare.dao.NotificaDAO;
import it.uniroma2.petcare.exception.DAOException;
import it.uniroma2.petcare.model.Notifica;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// DAO in memoria per le notifiche (modalita' Demo), appoggiato a MemoryDataStore
public class NotificaDaoMemory implements NotificaDAO {

    private final MemoryDataStore dataStore;

    public NotificaDaoMemory() {
        this.dataStore = MemoryDataStore.getInstance();
    }

    // Salva una nuova notifica generando sempre un nuovo ID progressivo e lo restituisce
    @Override
    public int salva(Notifica notifica) throws DAOException {
        if (notifica == null) {
            throw new DAOException("Impossibile salvare una notifica null.");
        }
        int idGenerato = dataStore.prossimoIdNotifica();
        Notifica daSalvare = new Notifica(
                idGenerato,
                notifica.getDestinatarioEmail(),
                notifica.getMessaggio(),
                notifica.getDataOra(),
                notifica.isLetta()
        );
        dataStore.salvaNotifica(daSalvare);
        return idGenerato;
    }

    // Restituisce tutte le notifiche di un utente ordinate per ID crescente
    @Override
    public List<Notifica> trovaPerDestinatario(String destinatarioEmail) {
        List<Notifica> risultato = new ArrayList<>();
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
            return risultato;
        }
        String emailTarget = destinatarioEmail.trim().toLowerCase();
        for (Notifica n : dataStore.getTutteNotifiche().values()) {
            if (n.getDestinatarioEmail().equalsIgnoreCase(emailTarget)) {
                risultato.add(n);
            }
        }
        risultato.sort(Comparator.comparingInt(Notifica::getId));
        return risultato;
    }

    // Conta quante notifiche non ancora lette ha un utente
    @Override
    public int contaNonLette(String destinatarioEmail) {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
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

    // Segna come lette tutte le notifiche non lette dell'utente
    @Override
    public void segnaTutteComeLette(String destinatarioEmail) {
        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty()) {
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
