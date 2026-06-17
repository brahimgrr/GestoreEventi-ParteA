package it.unibs.ingsoft.v4.presentation.view.contract;

import it.unibs.ingsoft.v4.domain.Proposta;

import java.util.List;
import java.util.Map;

/**
 * Validatore funzionale per un singolo campo di una proposta nel contesto dei valori correnti.
 *
 * @return lista di messaggi di errore (vuota se il valore è valido)
 */
@FunctionalInterface
public interface ProposalFieldValidator {
    List<String> validate(Proposta proposta, Map<String, String> valoriCorrenti, String nomeCampo, String valore);
}
