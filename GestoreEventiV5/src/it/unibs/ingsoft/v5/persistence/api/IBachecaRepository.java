package it.unibs.ingsoft.v5.persistence.api;

import it.unibs.ingsoft.v5.domain.Bacheca;

/**
 * Repository per la bacheca delle proposte.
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
