package it.unibs.ingsoft.v3.persistence.api;

import it.unibs.ingsoft.v3.domain.Catalogo;

/**
 * Astrazione repository per il catalogo campi/categorie.
 * Un'implementazione diversa (JSON, in-memory per i test) può essere sostituita
 * senza modificare alcuna classe di servizio.
 */
public interface ICatalogoRepository {
    /**
     * Carica il catalogo dalla persistenza, o restituisce un catalogo nuovo se non ancora salvato.
     *
     * @return il catalogo caricato o appena creato; mai {@code null}
     */
    Catalogo get();

    /**
     * Persiste lo snapshot corrente del catalogo.
     */
    void save();

}
