package it.unibs.ingsoft.v2.presentation.view.contract;

import it.unibs.ingsoft.v2.domain.Categoria;
import it.unibs.ingsoft.v2.domain.Proposta;
import it.unibs.ingsoft.v2.domain.TipoDato;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Sotto-interfaccia ISP: operazioni pure di acquisizione input.
 * Le implementazioni che necessitano solo di leggere l'input dell'utente (ad es. un driver di test)
 * dipendono solo da questa interfaccia ristretta.
 */
public interface IInputView {
    /**
     * Legge una stringa dall'utente. Le implementazioni devono rilevare la parola chiave di annullamento
     * ("annulla") e lanciare {@link OperationCancelledException} quando viene digitata.
     */
    String acquisisciStringa(String prompt);

    /**
     * Ripropone il prompt finché il predicato fornito non è soddisfatto, mostrando il messaggio di errore in caso di fallimento.
     */
    String acquisisciStringaConValidazione(String prompt, Predicate<String> validatore, String errorMsg);

    String acquisisciPassword(String prompt);

    int acquisisciIntero(String prompt, int min, int max);

    boolean acquisisciSiNo(String prompt);

    TipoDato acquisisciTipoDato(String prompt);

    /**
     * Raccoglie interattivamente un elenco di nomi con rilevamento inline dei duplicati
     * e un passo di revisione/conferma prima di restituire.
     */
    List<String> acquisisciListaNomi(String titolo);

    /**
     * Mostra una lista numerata e restituisce l'elemento selezionato,
     * o {@link Optional#empty()} se l'utente sceglie 0 (Annulla).
     */
    <T> Optional<T> selezionaElemento(String prompt, List<T> elementi);

    /**
     * Come {@link #selezionaElemento} ma aggiunge informazioni extra per ciascun elemento
     * (ad es. "[obbligatorio]" o "[facoltativo]").
     */
    <T> Optional<T> selezionaElementoConInfo(String prompt, List<T> elementi,
                                             Function<T, String> infoMapper);

    /**
     * Mostra una lista numerata di categorie e restituisce l'indice (0-based) di quella selezionata,
     * o vuoto se l'utente annulla.
     */
    OptionalInt selezionaCategoria(List<Categoria> categorie);

    /**
     * Esegue il form completo della proposta e restituisce i valori inseriti, o vuoto se l'utente annulla.
     */
    Optional<Map<String, String>> acquisisciValoriProposta(Proposta proposta, ProposalFieldValidator validator);

    /**
     * Esegue un form di correzione limitato ai nomi di campo indicati e restituisce i valori modificati,
     * o vuoto se l'utente annulla.
     */
    Optional<Map<String, String>> correggiCampiProposta(Proposta proposta, Set<String> nomiCampi, ProposalFieldValidator validator);
}
