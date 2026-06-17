package it.unibs.ingsoft.v3.application;

import it.unibs.ingsoft.v3.domain.*;
import it.unibs.ingsoft.v3.persistence.api.IBachecaRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Gestisce il ciclo di vita delle proposte: creazione, validazione, pubblicazione e query sulla bacheca.
 *
 * <h3>Transizioni di stato</h3>
 * <pre>  creaProposta()     → BOZZA
 *   validaProposta()   → VALIDA (o rimane BOZZA in caso di errori)
 *   pubblicaProposta() → APERTA (persistita)</pre>
 *
 * <h3>Helper per le date</h3>
 * I tre metodi statici {@code is*Valido} sono l'unica fonte di verità per
 * i controlli sui limiti di data usati da {@link #validaProposta}.
 */
public final class PropostaService {
    public static final String CAMPO_TITOLO = AppConstants.CAMPO_TITOLO;
    public static final String CAMPO_TERMINE_ISCRIZIONE = AppConstants.CAMPO_TERMINE_ISCRIZIONE;
    public static final String CAMPO_DATA = AppConstants.CAMPO_DATA;
    public static final String CAMPO_DATA_CONCLUSIVA = AppConstants.CAMPO_DATA_CONCLUSIVA;
    public static final String CAMPO_ORA = AppConstants.CAMPO_ORA;
    public static final String CAMPO_LUOGO = AppConstants.CAMPO_LUOGO;
    public static final String CAMPO_QUOTA = AppConstants.CAMPO_QUOTA;
    public static final String CAMPO_NUM_PARTECIPANTI = AppConstants.CAMPO_NUM_PARTECIPANTI;

    private final IBachecaRepository bachecaRepo;

    /**
     * In-memory list of valid but unpublished proposals (session-scoped, discarded on logout).
     */
    private final List<Proposta> proposteValide = new ArrayList<>();

    public PropostaService(IBachecaRepository bachecaRepo) {
        this.bachecaRepo = Objects.requireNonNull(bachecaRepo);
    }

    /**
     * Vero quando {@code termine} è strettamente successivo a oggi (come richiesto dalla specifica).
     */
    public static boolean isTermineIscrizioneValido(LocalDate termine) {
        return termine != null && termine.isAfter(LocalDate.now(AppConstants.clock));
    }

    /**
     * Vero quando {@code dataEvento} è almeno 2 giorni dopo {@code termine}.
     */
    public static boolean isDataEventoValida(LocalDate dataEvento, LocalDate termine) {
        return dataEvento != null && termine != null && dataEvento.isAfter(termine.plusDays(1));
    }

    /**
     * Vero quando {@code conclusiva} non è anteriore a {@code data}.
     */
    public static boolean isDataConclusivaValida(LocalDate conclusiva, LocalDate data) {
        return conclusiva != null && data != null && !conclusiva.isBefore(data);
    }

    /**
     * Saves a valid proposal in memory for later publication.
     *
     * @pre p.getStato() == StatoProposta.VALIDA
     */
    public void salvaProposta(Proposta p) {
        if (p.getStato() != StatoProposta.VALIDA)
            throw new IllegalStateException("Solo una proposta VALIDA può essere salvata.");
        rilevaDuplicatoAlSalvataggio(p);
        proposteValide.add(p);
    }

    /**
     * Returns the list of valid proposals saved in memory (not yet published).
     */
    public List<Proposta> getProposteValide() {
        return Collections.unmodifiableList(proposteValide);
    }

    /**
     * Removes a proposal from the in-memory valid list (e.g. after publication).
     */
    public void rimuoviPropostaValida(Proposta p) {
        proposteValide.remove(p);
    }

    /**
     * Discards all unpublished valid proposals (called on logout).
     */
    public void clearProposteValide() {
        proposteValide.clear();
    }

    private Bacheca bacheca() {
        return bachecaRepo.get();
    }

    /**
     * Crea una nuova proposta in bozza per la categoria indicata.
     *
     * @throws IllegalArgumentException se la categoria è {@code null}
     */
    public Proposta creaProposta(Categoria categoria, List<Campo> campiBase, List<Campo> campiComuni) {
        return new Proposta(categoria, campiBase, campiComuni);
    }

    /**
     * Valida la proposta rispetto ai campi obbligatori e ai vincoli sulle date.
     *
     * <p>Idempotente: se la proposta è già VALIDA, viene riportata a BOZZA prima
     * della ri-validazione, così lo stato riflette sempre l'esito più recente.</p>
     *
     * @return lista vuota in caso di successo (proposta impostata a VALIDA);
     * lista di messaggi di errore in caso di fallimento (proposta riportata a BOZZA)
     */
    public List<String> validaProposta(Proposta p) {
        p.revertToBozzaSilent();

        List<String> errori = new ArrayList<>();
        Map<String, String> valori = p.getValoriCampi();

        controllaCampiObbligatori(p.getCampi(), valori, errori);

        String numStr = valori.get(CAMPO_NUM_PARTECIPANTI);
        if (numStr != null && !numStr.isBlank()) {
            try {
                int n = Integer.parseInt(numStr.trim());
                if (n <= 0)
                    errori.add("\"" + CAMPO_NUM_PARTECIPANTI + "\" deve essere un intero positivo.");
            } catch (NumberFormatException e) {
                errori.add("\"" + CAMPO_NUM_PARTECIPANTI + "\" deve essere un intero valido.");
            }
        }

        LocalDate oggi = LocalDate.now(AppConstants.clock);
        LocalDate termineIscr = parseData(valori.get(CAMPO_TERMINE_ISCRIZIONE));
        LocalDate dataEvento = parseData(valori.get(CAMPO_DATA));
        LocalDate dataConclus = parseData(valori.get(CAMPO_DATA_CONCLUSIVA));

        if (termineIscr != null && !isTermineIscrizioneValido(termineIscr))
            errori.add("\"" + CAMPO_TERMINE_ISCRIZIONE + "\" deve essere successivo alla data odierna (" + oggi + ").");

        if (termineIscr != null && dataEvento != null && !isDataEventoValida(dataEvento, termineIscr))
            errori.add("\"" + CAMPO_DATA + "\" deve essere successivo di almeno 2 giorni rispetto a \""
                    + CAMPO_TERMINE_ISCRIZIONE + "\".");

        if (dataEvento != null && dataConclus != null && !isDataConclusivaValida(dataConclus, dataEvento))
            errori.add("\"" + CAMPO_DATA_CONCLUSIVA + "\" non può essere precedente a \"" + CAMPO_DATA + "\".");

        if (errori.isEmpty()) {
            p.setTermineIscrizione(termineIscr);
            p.setDataEvento(dataEvento);
            p.setStato(StatoProposta.VALIDA);
        }

        return errori;
    }

    /**
     * Valida un singolo campo nel contesto dei valori correnti della proposta.
     * Usato durante l'inserimento interattivo per fornire un feedback immediato sulle regole di business.
     */
    public List<String> validaCampo(Proposta proposta, Map<String, String> valoriCorrenti, String nomeCampo, String valore) {
        Map<String, String> valori = new LinkedHashMap<>(proposta.getValoriCampi());
        valori.putAll(valoriCorrenti);
        valori.put(nomeCampo, valore);

        List<String> errori = new ArrayList<>();
        LocalDate termineIscr = parseData(valori.get(CAMPO_TERMINE_ISCRIZIONE));
        LocalDate dataEvento = parseData(valori.get(CAMPO_DATA));
        LocalDate dataConclus = parseData(valori.get(CAMPO_DATA_CONCLUSIVA));

        switch (nomeCampo) {
            case CAMPO_TERMINE_ISCRIZIONE:
                if (termineIscr != null && !isTermineIscrizioneValido(termineIscr))
                    errori.add("\"" + CAMPO_TERMINE_ISCRIZIONE + "\" deve essere successivo alla data odierna.");
                if (termineIscr != null && dataEvento != null && !isDataEventoValida(dataEvento, termineIscr))
                    errori.add("\"" + CAMPO_DATA + "\" deve essere successivo di almeno 2 giorni rispetto a \"" +
                            CAMPO_TERMINE_ISCRIZIONE + "\".");
                break;

            case CAMPO_DATA:
                if (termineIscr != null && dataEvento != null && !isDataEventoValida(dataEvento, termineIscr))
                    errori.add("\"" + CAMPO_DATA + "\" deve essere successivo di almeno 2 giorni rispetto a \"" +
                            CAMPO_TERMINE_ISCRIZIONE + "\".");
                if (dataEvento != null && dataConclus != null && !isDataConclusivaValida(dataConclus, dataEvento))
                    errori.add("\"" + CAMPO_DATA_CONCLUSIVA + "\" non può essere precedente a \"" + CAMPO_DATA + "\".");
                break;

            case CAMPO_DATA_CONCLUSIVA:
                if (dataEvento != null && dataConclus != null && !isDataConclusivaValida(dataConclus, dataEvento))
                    errori.add("\"" + CAMPO_DATA_CONCLUSIVA + "\" non può essere precedente a \"" + CAMPO_DATA + "\".");
                break;

            default:
                break;
        }

        return errori;
    }

    private void controllaCampiObbligatori(List<Campo> campi, Map<String, String> valori, List<String> errori) {
        for (Campo c : campi) {
            if (c.isObbligatorio()) {
                String v = valori.get(c.getNome());
                if (v == null || v.isBlank())
                    errori.add("Campo obbligatorio mancante: \"" + c.getNome() + "\".");
            }
        }
    }

    private LocalDate parseData(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.trim(), AppConstants.DATE_FMT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Pubblica una proposta valida sulla bacheca (VALIDA → APERTA) e la persiste.
     *
     * @throws IllegalStateException se la proposta non è VALIDA, se il termine di iscrizione
     *                               è già scaduto, o se esiste un duplicato
     * @pre p.getStato() == StatoProposta.VALIDA
     */
    public void pubblicaProposta(Proposta p) {
        if (p.getStato() != StatoProposta.VALIDA)
            throw new IllegalStateException("La proposta deve essere in stato VALIDA per essere pubblicata.");

        LocalDate oggi = LocalDate.now(AppConstants.clock);
        if (p.getTermineIscrizione() != null && !p.getTermineIscrizione().isAfter(oggi))
            throw new IllegalStateException(
                    "Non è più possibile pubblicare: il termine di iscrizione ("
                            + p.getTermineIscrizione() + ") è già scaduto. Rivalidare la proposta.");

        rilevaDuplicato(p);

        p.setStato(StatoProposta.APERTA);
        p.setDataPubblicazione(oggi);
        bacheca().addProposta(p);
        bachecaRepo.save();
    }

    /**
     * Verifica i duplicati al momento del salvataggio: confronta sia con le proposte pubblicate (bacheca)
     * sia con le proposte VALIDE in memoria. Protegge sia i flussi interattivi che quelli batch.
     */
    private void rilevaDuplicatoAlSalvataggio(Proposta p) {
        String chiave = p.getChiaveIdentita();

        boolean inBacheca = bacheca().getProposte().stream()
                .anyMatch(e -> e.getChiaveIdentita().equals(chiave));
        boolean inValide = proposteValide.stream()
                .anyMatch(e -> e.getChiaveIdentita().equals(chiave));

        if (inBacheca || inValide)
            throw new IllegalStateException(
                    "Esiste già una proposta con lo stesso Titolo, Data, Ora e Luogo.");
    }

    /**
     * Verifica i duplicati al momento della pubblicazione: confronta solo con le proposte già pubblicate.
     */
    private void rilevaDuplicato(Proposta p) {
        String chiave = p.getChiaveIdentita();

        boolean duplicato = bacheca().getProposte().stream()
                .anyMatch(e -> e.getChiaveIdentita().equals(chiave));

        if (duplicato)
            throw new IllegalStateException("Esiste già una proposta con lo stesso Titolo, Data, Ora e Luogo.");
    }

    /**
     * Restituisce tutte le proposte (qualsiasi stato) come lista piatta.
     */
    public List<Proposta> getTutteLeProposte() {
        return Collections.unmodifiableList(bacheca().getProposte());
    }

    /**
     * Restituisce tutte le proposte APERTE come lista piatta.
     */
    public List<Proposta> getBacheca() {
        return bacheca().getProposte().stream()
                .filter(p -> p.getStato() == StatoProposta.APERTA)
                .collect(Collectors.toList());
    }

    /**
     * Restituisce tutte le proposte (qualsiasi stato) raggruppate per stato corrente.
     */
    public Map<StatoProposta, List<Proposta>> getPropostePerStato() {
        Map<StatoProposta, List<Proposta>> mappa = new LinkedHashMap<>();
        for (Proposta p : getTutteLeProposte())
            mappa.computeIfAbsent(p.getStato(), k -> new ArrayList<>()).add(p);
        return mappa;
    }

    /**
     * Restituisce tutte le proposte APERTE raggruppate per nome di categoria.
     */
    public Map<String, List<Proposta>> getBachecaPerCategoria() {
        Map<String, List<Proposta>> mappa = new LinkedHashMap<>();
        for (Proposta p : bacheca().getProposte()) {
            if (p.getStato() == StatoProposta.APERTA)
                mappa.computeIfAbsent(p.getCategoria().getNome(), k -> new ArrayList<>()).add(p);
        }
        return mappa;
    }

    /**
     * Restituisce il sottoinsieme dei campi i cui nomi compaiono nella lista di errori.
     *
     * <p>Usa il confronto tra virgolette ({@code "\"nome\""}) per evitare che un campo
     * chiamato {@code "Data"} venga abbinato erroneamente a un messaggio che menziona
     * {@code "Data conclusiva"}.</p>
     */
    public List<Campo> getCampiConErrore(Proposta p, List<String> errori) {
        return p.getCampi().stream()
                .filter(c -> {
                    String quoted = "\"" + c.getNome() + "\"";
                    return errori.stream().anyMatch(e -> e.contains(quoted));
                })
                .collect(Collectors.toList());
    }

}
