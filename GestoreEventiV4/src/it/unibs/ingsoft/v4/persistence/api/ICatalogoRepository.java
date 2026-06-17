package it.unibs.ingsoft.v4.persistence.api;

import it.unibs.ingsoft.v4.domain.Catalogo;

/**
 * Astrazione repository per il catalogo campi/categorie.
 * Implementazioni diverse (JSON, in-memory per i test) possono essere sostituite
 * senza modificare alcuna classe di servizio.
 */
public interface ICatalogoRepository {
    /**
     * Carica il catalogo dalla persistenza, o restituisce un catalogo vuoto se non ancora salvato.
     *
     * @return il catalogo caricato o appena creato; mai {@code null}
     */
    Catalogo get();

    /**
     * Persiste lo stato corrente del catalogo.
     */
    void save();
}
