package it.unibs.ingsoft.v1.presentation.view.contract;

/**
 * Interfaccia di view composita usata dai controller.
 * I componenti che necessitano solo di output dipendono da {@link IOutputView};
 * quelli che necessitano solo di input dipendono da {@link IInputView}.
 */
public interface IAppView extends IOutputView, IInputView {
}
