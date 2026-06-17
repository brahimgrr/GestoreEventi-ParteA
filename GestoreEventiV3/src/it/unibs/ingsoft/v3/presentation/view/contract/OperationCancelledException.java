package it.unibs.ingsoft.v3.presentation.view.contract;

/**
 * Lanciata quando l'utente annulla esplicitamente un'operazione in corso.
 * Questa eccezione vive nel package del contratto view affinché i controller possano
 * intercettarla senza dipendere da alcuna implementazione concreta della view (es. ConsoleUI).
 */
public class OperationCancelledException extends RuntimeException {
    public OperationCancelledException() {
        super("Operazione annullata dall'utente.");
    }
}
