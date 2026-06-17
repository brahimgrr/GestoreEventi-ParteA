package it.unibs.ingsoft.v2.persistence.api;

import it.unibs.ingsoft.v2.domain.Catalogo;

/**
 * Astrazione repository per il catalogo di campi e categorie.
 * Un'implementazione diversa (JSON, in-memory per i test) può essere
 * sostituita senza modificare alcuna classe di servizio.
 */
public interface ICatalogoRepository {
    /**
     * Carica il catalogo dalla persistenza, o restituisce un catalogo vuoto se non esiste ancora.
     *
     * @return il catalogo caricato o nuovo; mai {@code null}
     */
    Catalogo get();

    /**
     * Persiste lo snapshot corrente del catalogo.
     */
    void save();
}
