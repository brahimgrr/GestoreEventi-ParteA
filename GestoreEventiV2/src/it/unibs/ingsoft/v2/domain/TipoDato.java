package it.unibs.ingsoft.v2.domain;

/**
 * Tipo di dato del valore di un campo.
 * Descrive il formato atteso del contenuto del campo e consente di validare l'input dell'utente.
 */
public enum TipoDato {
    STRINGA,
    INTERO,
    DECIMALE,
    DATA,
    ORA,
    BOOLEANO
}
