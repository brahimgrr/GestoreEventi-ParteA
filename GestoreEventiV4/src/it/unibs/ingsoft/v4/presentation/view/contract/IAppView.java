package it.unibs.ingsoft.v4.presentation.view.contract;

/**
 * Interfaccia di vista composta usata dai controller.
 * I componenti che necessitano solo di output dipendono da {@link IOutputView};
 * quelli che necessitano solo di input dipendono da {@link IInputView}.
 */
public interface IAppView extends IOutputView, IInputView {
    /**
     * Suggerimento contestuale mostrato all'inizio di ogni form che accetta input libero.
     */
    String HINT_ANNULLA = "Digita 'annulla' per annullare.";
}
