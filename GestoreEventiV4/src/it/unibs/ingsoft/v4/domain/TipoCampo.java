package it.unibs.ingsoft.v4.domain;

/**
 * Classificazione di un {@link Campo} in base al suo ambito.
 * <ul>
 *   <li>{@code BASE} — comune a tutte le categorie, fissato in fase di configurazione iniziale.</li>
 *   <li>{@code COMUNE} — aggiunto dal configuratore, valido per tutte le categorie.</li>
 *   <li>{@code SPECIFICO} — valido solo per una singola categoria.</li>
 * </ul>
 */
public enum TipoCampo {
    BASE,
    COMUNE,
    SPECIFICO
}
