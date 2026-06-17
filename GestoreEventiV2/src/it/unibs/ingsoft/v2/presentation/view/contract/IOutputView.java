package it.unibs.ingsoft.v2.presentation.view.contract;

import it.unibs.ingsoft.v2.domain.Campo;
import it.unibs.ingsoft.v2.domain.Categoria;
import it.unibs.ingsoft.v2.domain.Proposta;

import java.util.List;
import java.util.Map;

/**
 * Sotto-interfaccia ISP: operazioni pure di output/visualizzazione.
 * Le implementazioni che necessitano solo di produrre output (ad es. un logger, una spia di test)
 * dipendono solo da questa interfaccia ristretta.
 *
 * <p>Questa interfaccia espone direttamente gli oggetti di dominio perché la CLI corrente
 * li renderizza senza un ulteriore livello di presentazione.</p>
 */
public interface IOutputView {
    void stampa(String testo);

    void newLine();

    void header(String titolo);

    void stampaSezione(String titolo);

    void stampaCampi(List<Campo> campi);

    void stampaCategorie(List<Categoria> categorie);

    /**
     * Mostra le categorie con i rispettivi campi specifici elencati sotto ciascuna.
     */
    void stampaCategorieDettaglio(Map<String, List<String>> categorieConCampi);

    /**
     * Mostra un menu numerato; {@code 0} esce/torna con l'etichetta "Esci".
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
     * Mostra la bacheca organizzata per categoria.
     */
    void mostraBacheca(Map<String, List<Proposta>> bacheca);

    /**
     * Mostra un riepilogo sintetico di una singola proposta.
     */
    void mostraRiepilogoProposta(Proposta proposta);

    /**
     * Stampa una riga vuota e attende INVIO — pratico per il pattern comune di fine azione.
     */
    default void pausaConSpaziatura() {
        newLine();
        pausa();
    }
}
