package it.unibs.ingsoft.v4.presentation.view.contract;

/**
 * Lanciata quando l'utente annulla esplicitamente un'operazione in corso.
 * Vive nel package del contratto della vista così i controller possono intercettarla
 * senza dipendere da alcuna implementazione concreta (es. ConsoleUI).
 */
public class OperationCancelledException extends RuntimeException {
    public OperationCancelledException() {
        super("Operazione annullata dall'utente.");
    }
}
