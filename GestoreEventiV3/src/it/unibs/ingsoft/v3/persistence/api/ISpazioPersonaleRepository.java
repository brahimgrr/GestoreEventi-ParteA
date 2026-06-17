package it.unibs.ingsoft.v3.persistence.api;

import it.unibs.ingsoft.v3.domain.SpazioPersonale;

/**
 * Astrazione repository per lo spazio personale (notifiche) dei fruitori.
 */
public interface ISpazioPersonaleRepository {
    /**
     * Restituisce lo spazio personale (notifiche) del fruitore indicato.
     *
     * @param username lo username del fruitore
     * @return il {@link SpazioPersonale} associato all'utente
     * @pre username != null
     * @post result != null
     */
    SpazioPersonale get(String username);

    /**
     * Persiste i dati dello spazio personale.
     */
    void save();
}
