package it.unibs.ingsoft.v1.presentation.view.contract;

/**
 * Lanciata quando l'utente annulla esplicitamente un'operazione in corso.
 * Risiede nel package del contratto di view così i controller possono intercettarla
 * senza dipendere da alcuna implementazione concreta (ad es. {@code ConsoleUI}).
 */
public class OperationCancelledException extends RuntimeException {
    public OperationCancelledException() {
        super("Operazione annullata dall'utente.");
    }
}
