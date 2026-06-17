package it.unibs.ingsoft.v4.application;

import it.unibs.ingsoft.v4.domain.Notifica;
import it.unibs.ingsoft.v4.domain.SpazioPersonale;
import it.unibs.ingsoft.v4.persistence.api.ISpazioPersonaleRepository;

import java.util.List;
import java.util.Objects;

/**
 * Gestisce le notifiche degli utenti (spazio personale).
 */
public final class NotificationService {

    private final ISpazioPersonaleRepository repo;

    public NotificationService(ISpazioPersonaleRepository repo) {
        this.repo = Objects.requireNonNull(repo);
    }

    /**
     * Invia una notifica a un determinato fruitore.
     *
     * @param username username del fruitore
     * @param notifica la notifica da salvare
     * @pre username != null &amp;&amp; notifica != null
     */
    public void inviaNotifica(String username, Notifica notifica) {
        if (username == null || notifica == null) return;
        SpazioPersonale sp = repo.get(username);
        sp.addNotifica(notifica);
        repo.save();
    }

    /**
     * @return lista immutabile delle notifiche del fruitore
     * @pre username != null
     */
    public List<Notifica> getNotifiche(String username) {
        return repo.get(username).getNotifiche();
    }

    /**
     * Elimina una specifica notifica dallo spazio personale del fruitore.
     *
     * @pre username != null &amp;&amp; notifica != null
     */
    public void cancellaNotifica(String username, Notifica notifica) {
        SpazioPersonale sp = repo.get(username);
        sp.removeNotifica(notifica);
        repo.save();
    }
}
