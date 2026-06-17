package it.unibs.ingsoft.v1.presentation.view.contract;

import it.unibs.ingsoft.v1.domain.Campo;
import it.unibs.ingsoft.v1.domain.Categoria;

import java.util.List;
import java.util.Map;

/**
 * Sotto-interfaccia ISP per le sole operazioni di output/visualizzazione.
 * Le implementazioni che necessitano solo di produrre output (ad es. un logger, un test spy)
 * dipendono solo da questa interfaccia ristretta.
 */
public interface IOutputView {
    void stampa(String testo);

    void newLine();

    void header(String titolo);

    void stampaSezione(String titolo);

    void stampaCampi(List<Campo> campi);

    void stampaCategorie(List<Categoria> categorie);

    /**
     * Visualizza le categorie con i rispettivi campi specifici elencati sotto ciascuna.
     */
    void stampaCategorieDettaglio(Map<String, List<String>> categorieConCampi);

    /**
     * Visualizza un menu numerato; {@code 0} esce/torna con l'etichetta "Torna".
     */
    void stampaMenu(String titolo, String[] voci);

    /**
     * Visualizza un menu numerato; {@code 0} esce/torna con l'etichetta personalizzata {@code uscitaLabel}.
     */
    void stampaMenu(String titolo, String[] voci, String uscitaLabel);

    void pausa();

    void stampaSuccesso(String msg);

    void stampaErrore(String msg);

    void stampaAvviso(String msg);

    void stampaInfo(String msg);

    /**
     * Stampa una riga vuota e attende INVIO — convenienza per il pattern di fine azione.
     */
    default void pausaConSpaziatura() {
        newLine();
        pausa();
    }
}
