package it.unibs.ingsoft.v1.domain;

/**
 * Classificazione di un campo: base (fisso per tutti gli eventi), comune (condiviso tra categorie)
 * o specifico (proprio di una singola categoria).
 */
public enum TipoCampo {
    BASE,
    COMUNE,
    SPECIFICO
}
