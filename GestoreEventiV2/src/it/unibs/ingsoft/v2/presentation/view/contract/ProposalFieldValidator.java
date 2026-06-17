package it.unibs.ingsoft.v2.presentation.view.contract;

import it.unibs.ingsoft.v2.domain.Proposta;

import java.util.List;
import java.util.Map;

/**
 * Interfaccia funzionale per la validazione interattiva dei campi di una proposta.
 * Consente alla vista di delegare la logica di business al servizio senza dipendere direttamente da esso.
 */
@FunctionalInterface
public interface ProposalFieldValidator {
    List<String> validate(Proposta proposta, Map<String, String> valoriCorrenti, String nomeCampo, String valore);
}
