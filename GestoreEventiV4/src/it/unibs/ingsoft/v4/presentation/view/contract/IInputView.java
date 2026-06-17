package it.unibs.ingsoft.v4.presentation.view.contract;

import it.unibs.ingsoft.v4.domain.Categoria;
import it.unibs.ingsoft.v4.domain.Proposta;
import it.unibs.ingsoft.v4.domain.TipoDato;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Sotto-interfaccia ISP: operazioni pure di acquisizione input.
 * Le implementazioni che necessitano solo di leggere l'input (es. driver di test scriptato)
 * dipendono solo da questa interfaccia ristretta.
 */
public interface IInputView {
    /**
     * Legge una stringa dall'utente. Le implementazioni devono rilevare la parola chiave di annullamento
     * ("annulla") e lanciare {@link OperationCancelledException} quando viene digitata.
     */
    String acquisisciStringa(String prompt);

    /**
     * Ripete il prompt fino a quando il predicato è soddisfatto, mostrando il messaggio di errore in caso di fallimento.
     */
    String acquisisciStringaConValidazione(String prompt, Predicate<String> validatore, String errorMsg);

    String acquisisciPassword(String prompt);

    int acquisisciIntero(String prompt, int min, int max);

    boolean acquisisciSiNo(String prompt);

    TipoDato acquisisciTipoDato(String prompt);

    /**
     * Raccoglie interattivamente un elenco di nomi con rilevamento duplicati inline
     * e un passaggio di revisione/conferma prima di restituire il risultato.
     */
    List<String> acquisisciListaNomi(String titolo);

    /**
     * Presenta una lista numerata e restituisce l'elemento selezionato,
     * o {@link Optional#empty()} se l'utente sceglie 0 (Annulla).
     */
    <T> Optional<T> selezionaElemento(String prompt, List<T> elementi);

    /**
     * Come {@link #selezionaElemento} ma aggiunge informazioni extra per ogni elemento
     * (es. "[obbligatorio]" o "[facoltativo]").
     */
    <T> Optional<T> selezionaElementoConInfo(String prompt, List<T> elementi,
                                             Function<T, String> infoMapper);

    /**
     * Mostra una lista numerata di categorie e restituisce l'indice 0-based di quella selezionata,
     * o empty se l'utente annulla.
     */
    OptionalInt selezionaCategoria(List<Categoria> categorie);

    /**
     * Esegue il form completo di compilazione proposta e restituisce i valori inseriti,
     * o empty se l'utente annulla.
     */
    Optional<Map<String, String>> acquisisciValoriProposta(Proposta proposta, ProposalFieldValidator validator);

    /**
     * Esegue un form di correzione limitato ai campi indicati e restituisce i valori modificati,
     * o empty se l'utente annulla.
     */
    Optional<Map<String, String>> correggiCampiProposta(Proposta proposta, Set<String> nomiCampi, ProposalFieldValidator validator);
}
