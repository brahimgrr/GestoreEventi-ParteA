package it.unibs.ingsoft.v4.persistence.api;

import it.unibs.ingsoft.v4.domain.SpazioPersonale;

/**
 * Astrazione repository per gli spazi personali dei fruitori (notifiche).
 */
public interface ISpazioPersonaleRepository {
    /**
     * Recupera lo spazio personale del fruitore indicato, creandolo se non esiste.
     *
     * @param username username del fruitore
     * @return lo spazio personale del fruitore
     * @pre username != null
     * @post result != null
     */
    SpazioPersonale get(String username);

    /**
     * Persiste lo stato corrente degli spazi personali.
     */
    void save();
}
