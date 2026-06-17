package it.unibs.ingsoft.v1.presentation.view.contract;

import it.unibs.ingsoft.v1.domain.TipoDato;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Sotto-interfaccia ISP per le sole operazioni di acquisizione input.
 * Le implementazioni che necessitano solo di leggere l'input utente (ad es. un driver di test scriptato)
 * dipendono solo da questa interfaccia ristretta.
 */
public interface IInputView {
    /**
     * Messaggio di aiuto mostrato all'inizio di ogni form che accetta testo libero.
     */
    String HINT_ANNULLA = "Digita 'annulla' per annullare.";

    /**
     * Legge una stringa dall'utente. Le implementazioni devono rilevare la parola chiave "annulla"
     * e lanciare {@link OperationCancelledException} quando viene digitata.
     */
    String acquisisciStringa(String prompt);

    /**
     * Ripete il prompt finché il predicato non è soddisfatto, mostrando {@code errorMsg} in caso di errore.
     */
    String acquisisciStringaConValidazione(String prompt, Predicate<String> validatore, String errorMsg);

    String acquisisciPassword(String prompt);

    int acquisisciIntero(String prompt, int min, int max);

    boolean acquisisciSiNo(String prompt);

    TipoDato acquisisciTipoDato(String prompt);

    /**
     * Raccoglie interattivamente una lista di nomi con rilevamento duplicati inline
     * e una fase di riepilogo/conferma prima di restituire.
     */
    List<String> acquisisciListaNomi(String titolo);

    /**
     * Presenta una lista numerata e restituisce l'elemento selezionato,
     * oppure {@link Optional#empty()} se l'utente sceglie 0 (Annulla).
     */
    <T> Optional<T> selezionaElemento(String prompt, List<T> elementi);

    /**
     * Come {@link #selezionaElemento} ma aggiunge informazioni extra per ogni elemento
     * (ad es. "[obbligatorio]" o "[facoltativo]").
     */
    <T> Optional<T> selezionaElementoConInfo(String prompt, List<T> elementi,
                                             Function<T, String> infoMapper);
}
