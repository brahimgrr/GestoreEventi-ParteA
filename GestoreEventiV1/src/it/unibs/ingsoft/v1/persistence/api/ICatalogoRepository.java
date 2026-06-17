package it.unibs.ingsoft.v1.persistence.api;

import it.unibs.ingsoft.v1.domain.Catalogo;
import it.unibs.ingsoft.v1.persistence.impl.FileCatalogoRepository;

/**
 * Astrazione repository per il catalogo di campi e categorie.
 * I service dipendono da questa interfaccia, non dall'implementazione concreta
 * {@link FileCatalogoRepository}, rispettando il principio DIP.
 * Un'implementazione alternativa (in-memory per i test) può essere sostituita
 * senza modificare nessun service.
 */
public interface ICatalogoRepository {
    /**
     * Carica il catalogo dalla persistenza, oppure restituisce un catalogo vuoto se non esiste ancora.
     *
     * @return il catalogo caricato o appena creato; mai {@code null}
     */
    Catalogo get();

    /**
     * Persiste lo stato corrente del catalogo.
     *
     * @post lo stato del catalogo è salvato su disco
     */
    void save();

}
