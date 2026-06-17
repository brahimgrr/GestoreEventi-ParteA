package it.unibs.ingsoft.v2.presentation.view.contract;

/**
 * Interfaccia di vista composta usata dai controller.
 * I componenti che necessitano solo dell'output dipendono da {@link IOutputView};
 * quelli che necessitano solo dell'input dipendono da {@link IInputView}.
 */
public interface IAppView extends IOutputView, IInputView {
    /**
     * Suggerimento contestuale mostrato all'inizio di ogni form che accetta testo libero.
     */
    String HINT_ANNULLA = "Digita 'annulla' per annullare.";
}
