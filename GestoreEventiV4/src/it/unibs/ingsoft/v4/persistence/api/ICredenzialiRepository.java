package it.unibs.ingsoft.v4.persistence.api;

import it.unibs.ingsoft.v4.domain.Credenziali;

/**
 * Astrazione repository per le credenziali degli utenti.
 * Soddisfa il DIP: {@link it.unibs.ingsoft.v4.application.AuthenticationService}
 * dipende da questa interfaccia, non dall'implementazione concreta su file.
 */
public interface ICredenzialiRepository {
    /**
     * Carica le credenziali dalla persistenza, o restituisce un oggetto vuoto se non ancora salvate.
     *
     * @return le credenziali caricate o appena create; mai {@code null}
     */
    Credenziali get();

    /**
     * Persiste lo stato corrente delle credenziali.
     */
    void save();
}
