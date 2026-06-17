package it.unibs.ingsoft.v2.persistence.api;

import it.unibs.ingsoft.v2.domain.Credenziali;

/**
 * Astrazione repository per le credenziali degli utenti.
 * Rispetta il DIP: {@link it.unibs.ingsoft.v2.application.AuthenticationService}
 * dipende da questa interfaccia, non dall'implementazione concreta su file.
 */
public interface ICredenzialiRepository {
    /**
     * Carica i dati utente dalla persistenza, o restituisce un oggetto vuoto se non esiste ancora.
     *
     * @return i dati utente caricati o nuovi; mai {@code null}
     */
    Credenziali get();

    /**
     * Persiste lo snapshot corrente delle credenziali.
     */
    void save();
}
