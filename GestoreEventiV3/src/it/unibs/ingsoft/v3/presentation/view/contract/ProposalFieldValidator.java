package it.unibs.ingsoft.v3.presentation.view.contract;

import it.unibs.ingsoft.v3.domain.Proposta;

import java.util.List;
import java.util.Map;

/**
 * Interfaccia funzionale per la validazione interattiva dei campi di una proposta.
 *
 * @return lista di messaggi di errore (vuota se il valore è valido)
 */
@FunctionalInterface
public interface ProposalFieldValidator {
    List<String> validate(Proposta proposta, Map<String, String> valoriCorrenti, String nomeCampo, String valore);
}
