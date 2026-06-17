package it.unibs.ingsoft.v3.presentation.view.contract;

import it.unibs.ingsoft.v3.domain.Campo;
import it.unibs.ingsoft.v3.domain.Categoria;
import it.unibs.ingsoft.v3.domain.Proposta;
import it.unibs.ingsoft.v3.domain.PropostaStateChange;

import java.util.List;
import java.util.Map;

/**
 * Sotto-interfaccia ISP: operazioni pure di output/visualizzazione.
 * Le implementazioni che hanno bisogno solo di produrre output (es. un logger, uno spy di test)
 * dipendono unicamente da questa interfaccia ristretta.
 *
 * <p>Questa interfaccia espone direttamente gli oggetti di dominio perché la CLI corrente
 * li visualizza senza un livello di presentazione aggiuntivo.</p>
 */
public interface IOutputView {
    void stampa(String testo);

    void newLine();

    void header(String titolo);

    void stampaSezione(String titolo);

    void stampaCampi(List<Campo> campi);

    void stampaCategorie(List<Categoria> categorie);

    /**
     * Displays categories with their specific fields listed below each.
     */
    void stampaCategorieDettaglio(Map<String, List<String>> categorieConCampi);

    /**
     * Displays a numbered menu; {@code 0} exits/goes back with the label "Esci".
     */
    void stampaMenu(String titolo, String[] voci);

    /**
     * Displays a numbered menu; {@code 0} exits/goes back with the custom {@code uscitaLabel}.
     */
    void stampaMenu(String titolo, String[] voci, String uscitaLabel);

    void pausa();

    void stampaSuccesso(String msg);

    void stampaErrore(String msg);

    void stampaAvviso(String msg);

    void stampaInfo(String msg);

    /**
     * Displays the bacheca (bulletin board) organised by category.
     */
    void mostraBacheca(Map<String, List<Proposta>> bacheca);

    /**
     * Displays a single-proposal summary box.
     */
    void mostraRiepilogoProposta(Proposta proposta);

    /**
     * Displays the list of subscribers for a proposal.
     */
    void mostraAderenti(List<String> aderenti);

    /**
     * Displays the state-change history of a proposal.
     */
    void mostraCronologiaStati(List<PropostaStateChange> history);

    /**
     * Prints a blank line then waits for ENTER — convenience for the common end-of-action pattern.
     */
    default void pausaConSpaziatura() {
        newLine();
        pausa();
    }
}
