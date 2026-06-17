package it.unibs.ingsoft.v1.persistence.api;

import it.unibs.ingsoft.v1.domain.Credenziali;

/**
 * Astrazione repository per le credenziali degli utenti.
 * Rispetta il principio DIP: {@link it.unibs.ingsoft.v1.application.AuthenticationService}
 * dipende da questa interfaccia, non dall'implementazione concreta su file.
 */
public interface ICredenzialiRepository {
    /**
     * Carica le credenziali dalla persistenza, oppure restituisce un oggetto vuoto se non esistono ancora.
     *
     * @return le credenziali caricate o appena create; mai {@code null}
     */
    Credenziali get();

    /**
     * Persiste lo stato corrente delle credenziali.
     *
     * @post le credenziali sono salvate su disco
     */
    void save();
}
