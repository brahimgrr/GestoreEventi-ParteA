package it.unibs.ingsoft.v2.persistence.api;

import it.unibs.ingsoft.v2.domain.Bacheca;

/**
 * Astrazione repository per la bacheca delle proposte pubblicate.
 * Rispetta il DIP: il servizio dipende da questa interfaccia, non dall'implementazione concreta.
 */
public interface IBachecaRepository {
    /**
     * Carica la bacheca dalla persistenza, o restituisce una bacheca vuota se non esiste ancora.
     *
     * @return la bacheca caricata o nuova; mai {@code null}
     */
    Bacheca get();

    /**
     * Persiste lo stato corrente della bacheca.
     */
    void save();
}
