package it.unibs.ingsoft.v4.persistence.api;

import it.unibs.ingsoft.v4.domain.Bacheca;

/**
 * Astrazione repository per la bacheca delle proposte.
 */
public interface IBachecaRepository {
    /**
     * @return la bacheca corrente; mai {@code null}
     */
    Bacheca get();

    /**
     * Persiste lo stato corrente della bacheca.
     */
    void save();
}
