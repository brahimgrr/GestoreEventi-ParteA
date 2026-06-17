package it.unibs.ingsoft.v3.persistence.api;

import it.unibs.ingsoft.v3.domain.Credenziali;

/**
 * Astrazione repository per le credenziali degli utenti.
 * Soddisfa il DIP: {@link it.unibs.ingsoft.v3.application.AuthenticationService}
 * dipende da questa interfaccia, non dall'implementazione concreta su file.
 */
public interface ICredenzialiRepository {
    /**
     * Carica i dati utente dalla persistenza, o restituisce un oggetto {@link Credenziali}
     * vuoto se non ancora salvati.
     *
     * @return i dati utente caricati o appena creati; mai {@code null}
     */
    Credenziali get();

    /**
     * Persiste lo snapshot corrente delle credenziali.
     */
    void save();
}
