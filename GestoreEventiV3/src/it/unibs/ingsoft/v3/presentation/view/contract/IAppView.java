package it.unibs.ingsoft.v3.presentation.view.contract;

/**
 * Interfaccia view composta usata dai controller.
 * I componenti che necessitano solo di output dipendono da {@link IOutputView};
 * quelli che necessitano solo di input dipendono da {@link IInputView}.
 */
public interface IAppView extends IOutputView, IInputView {
    /**
     * Context hint shown at the start of every form that accepts free-text input.
     */
    String HINT_ANNULLA = "Digita 'annulla' per annullare.";
}
