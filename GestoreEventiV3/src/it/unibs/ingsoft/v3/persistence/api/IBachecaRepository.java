package it.unibs.ingsoft.v3.persistence.api;

import it.unibs.ingsoft.v3.domain.Bacheca;

/**
 * Astrazione repository per la bacheca delle proposte.
 */
public interface IBachecaRepository {
    /**
     * Carica la bacheca dalla persistenza, o restituisce una nuova bacheca vuota.
     *
     * @return la bacheca caricata o appena creata; mai {@code null}
     */
    Bacheca get();

    /**
     * Persiste lo snapshot corrente della bacheca.
     */
    void save();
}
