package it.unibs.ingsoft.v4.presentation.view.contract;

import it.unibs.ingsoft.v4.domain.Campo;
import it.unibs.ingsoft.v4.domain.Categoria;
import it.unibs.ingsoft.v4.domain.Proposta;
import it.unibs.ingsoft.v4.domain.PropostaStateChange;

import java.util.List;
import java.util.Map;

/**
 * Sotto-interfaccia ISP: operazioni pure di output/visualizzazione.
 * Le implementazioni che necessitano solo di produrre output (es. logger, test spy)
 * dipendono solo da questa interfaccia ristretta.
 *
 * <p>Questa interfaccia espone direttamente gli oggetti di dominio perché la CLI corrente
 * li visualizza senza un ulteriore layer di presentazione.</p>
 */
public interface IOutputView {
    void stampa(String testo);

    void newLine();

    void header(String titolo);

    void stampaSezione(String titolo);

    void stampaCampi(List<Campo> campi);

    void stampaCategorie(List<Categoria> categorie);

    /**
     * Mostra le categorie con i rispettivi campi specifici elencati sotto.
     */
    void stampaCategorieDettaglio(Map<String, List<String>> categorieConCampi);

    /**
     * Mostra un menu numerato; {@code 0} esce/torna con etichetta "Torna".
     */
    void stampaMenu(String titolo, String[] voci);

    /**
     * Mostra un menu numerato; {@code 0} esce/torna con l'etichetta personalizzata {@code uscitaLabel}.
     */
    void stampaMenu(String titolo, String[] voci, String uscitaLabel);

    void pausa();

    void stampaSuccesso(String msg);

    void stampaErrore(String msg);

    void stampaAvviso(String msg);

    void stampaInfo(String msg);

    /**
     * Mostra la bacheca (proposte APERTA) organizzata per categoria.
     */
    void mostraBacheca(Map<String, List<Proposta>> bacheca);

    /**
     * Mostra il riepilogo di una singola proposta.
     */
    void mostraRiepilogoProposta(Proposta proposta);

    /**
     * Mostra l'elenco degli aderenti di una proposta.
     */
    void mostraAderenti(List<String> aderenti);

    /**
     * Mostra la cronologia degli stati di una proposta.
     */
    void mostraCronologiaStati(List<PropostaStateChange> history);

    /**
     * Stampa una riga vuota e attende INVIO — comodo per il pattern comune di fine azione.
     */
    default void pausaConSpaziatura() {
        newLine();
        pausa();
    }
}
