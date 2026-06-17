package it.unibs.ingsoft.v1.domain;

/**
 * Tipo di dato del valore di un campo.
 * Descrive il formato atteso del contenuto e sarà usato per la validazione dell'input nelle versioni successive.
 */
public enum TipoDato {
    STRINGA,
    INTERO,
    DECIMALE,
    DATA,
    ORA,
    BOOLEANO
}
