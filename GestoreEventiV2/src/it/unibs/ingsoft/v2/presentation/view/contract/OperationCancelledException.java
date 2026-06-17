package it.unibs.ingsoft.v2.presentation.view.contract;

/**
 * Lanciata quando l'utente annulla esplicitamente un'operazione in corso.
 * Questa eccezione risiede nel package del contratto di vista affinché i controller possano catturarla
 * senza dipendere da alcuna implementazione concreta della vista (ad es. ConsoleUI).
 */
public class OperationCancelledException extends RuntimeException {
    public OperationCancelledException() {
        super("Operazione annullata dall'utente.");
    }
}
