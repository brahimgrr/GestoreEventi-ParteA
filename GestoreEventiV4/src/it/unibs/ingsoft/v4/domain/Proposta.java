package it.unibs.ingsoft.v4.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.*;

/**
 * Proposta di evento.
 *
 * <p>Macchina a stati: BOZZA → VALIDA → APERTA → CONFERMATA → CONCLUSA
 * ↘          ↘
 * ANNULLATA    RITIRATA</p>
 *
 * <p>Invariante: {@code stato} rispetta sempre le transizioni definite in {@link StatoProposta}.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Proposta {
    private final List<Campo> campiBase;
    private final List<Campo> campiComuni;
    private final Categoria categoria;
    private final Map<String, String> valoriCampi;
    private final List<String> listaAderenti;
    private final List<PropostaStateChange> stateHistory;
    private StatoProposta stato;
    private LocalDate dataPubblicazione;
    private LocalDate termineIscrizione;
    private LocalDate dataEvento;

    /**
     * Crea una nuova proposta in bozza.
     *
     * @pre categoria != null
     */
    public Proposta(Categoria categoria, List<Campo> campiBase, List<Campo> campiComuni) {
        if (categoria == null)
            throw new IllegalArgumentException("La categoria non può essere null.");
        this.categoria = new Categoria(categoria);
        this.campiBase = campiBase == null
                ? new ArrayList<>()
                : campiBase.stream().map(Campo::new).toList();
        this.campiComuni = campiComuni == null
                ? new ArrayList<>()
                : campiComuni.stream().map(Campo::new).toList();
        this.valoriCampi = new LinkedHashMap<>();
        this.listaAderenti = new ArrayList<>();
        this.stateHistory = new ArrayList<>();
        this.stato = StatoProposta.BOZZA;
        this.stateHistory.add(new PropostaStateChange(StatoProposta.BOZZA, LocalDate.now(AppConstants.clock)));
    }

    /**
     * Factory di deserializzazione Jackson — ricostruisce una proposta già pubblicata.
     */
    @JsonCreator
    public static Proposta fromJson(
            @JsonProperty("campiBase") List<Campo> campiBase,
            @JsonProperty("campiComuni") List<Campo> campiComuni,
            @JsonProperty("categoria") Categoria categoria,
            @JsonProperty("valoriCampi") Map<String, String> valoriCampi,
            @JsonProperty("stato") StatoProposta stato,
            @JsonProperty("dataPubblicazione") LocalDate dataPubblicazione,
            @JsonProperty("termineIscrizione") LocalDate termineIscrizione,
            @JsonProperty("dataEvento") LocalDate dataEvento,
            @JsonProperty("listaAderenti") List<String> listaAderenti,
            @JsonProperty("stateHistory") List<PropostaStateChange> stateHistory) {
        Proposta p = new Proposta(categoria, campiBase, campiComuni);
        if (valoriCampi != null) p.valoriCampi.putAll(valoriCampi);
        if (stato != null) p.stato = stato;
        if (dataPubblicazione != null) p.dataPubblicazione = dataPubblicazione;
        if (termineIscrizione != null) p.termineIscrizione = termineIscrizione;
        if (dataEvento != null) p.dataEvento = dataEvento;

        p.listaAderenti.clear();
        if (listaAderenti != null) p.listaAderenti.addAll(listaAderenti);

        if (stateHistory != null && !stateHistory.isEmpty()) {
            p.stateHistory.clear();
            p.stateHistory.addAll(stateHistory);
        }
        return p;
    }

    /**
     * Costruisce la chiave di identità case-insensitive (Titolo|Data|Ora|Luogo) dai valori grezzi.
     * Usata per il rilevamento duplicati prima che esista un oggetto {@code Proposta}.
     */
    public static String chiaveIdentita(Map<String, String> valori) {
        return (valori.getOrDefault(AppConstants.CAMPO_TITOLO, "").trim() + "|"
                + valori.getOrDefault(AppConstants.CAMPO_DATA, "").trim() + "|"
                + valori.getOrDefault(AppConstants.CAMPO_ORA, "").trim() + "|"
                + valori.getOrDefault(AppConstants.CAMPO_LUOGO, "").trim()).toLowerCase();
    }

    public Categoria getCategoria() {
        return categoria;
    }

    @JsonIgnore
    public List<Campo> getCampi() {
        List<Campo> campiProposta = new ArrayList<>();
        campiProposta.addAll(campiBase);
        campiProposta.addAll(campiComuni);
        campiProposta.addAll(categoria.getCampiSpecifici());
        return campiProposta;
    }

    public StatoProposta getStato() {
        return stato;
    }

    /**
     * @throws IllegalArgumentException se {@code next} è null
     * @throws IllegalStateException    se la transizione non è consentita dalla macchina a stati
     * @pre next != null
     */
    public void setStato(StatoProposta next) {
        if (next == null)
            throw new IllegalArgumentException("Stato non può essere null.");
        if (!stato.canTransitionTo(next))
            throw new IllegalStateException("Transizione non valida: " + stato + " → " + next + ".");
        this.stato = next;
        this.stateHistory.add(new PropostaStateChange(next, LocalDate.now(AppConstants.clock)));
    }

    public LocalDate getDataPubblicazione() {
        return dataPubblicazione;
    }

    public void setDataPubblicazione(LocalDate d) {
        this.dataPubblicazione = d;
    }

    public LocalDate getTermineIscrizione() {
        return termineIscrizione;
    }

    public void setTermineIscrizione(LocalDate d) {
        this.termineIscrizione = d;
    }

    public LocalDate getDataEvento() {
        return dataEvento;
    }

    public void setDataEvento(LocalDate d) {
        this.dataEvento = d;
    }

    public Map<String, String> getValoriCampi() {
        return Collections.unmodifiableMap(valoriCampi);
    }

    public List<String> getListaAderenti() {
        return Collections.unmodifiableList(listaAderenti);
    }

    /**
     * @throws IllegalStateException se la proposta non è APERTA
     * @pre stato == StatoProposta.APERTA
     */
    public void addAderente(String username) {
        if (stato != StatoProposta.APERTA)
            throw new IllegalStateException("Impossibile aggiungere aderenti: la proposta non è APERTA.");
        if (!listaAderenti.contains(username)) {
            listaAderenti.add(username);
        }
    }

    /**
     * @throws IllegalStateException se la proposta non è APERTA
     * @pre stato == StatoProposta.APERTA
     */
    public void removeAderente(String username) {
        if (stato != StatoProposta.APERTA)
            throw new IllegalStateException("Impossibile rimuovere aderenti: la proposta non è APERTA.");
        listaAderenti.remove(username);
    }

    /**
     * Riporta lo stato a BOZZA senza registrare il cambio nella cronologia.
     * Usato solo durante la validazione per evitare di inquinare la cronologia
     * con cicli BOZZA/VALIDA pre-pubblicazione.
     */
    public void revertToBozzaSilent() {
        if (this.stato == StatoProposta.VALIDA) {
            this.stato = StatoProposta.BOZZA;
        }
    }

    public List<PropostaStateChange> getStateHistory() {
        return Collections.unmodifiableList(stateHistory);
    }

    @JsonIgnore
    public int getNumeroPartecipanti() {
        try {
            return Integer.parseInt(valoriCampi.getOrDefault(AppConstants.CAMPO_NUM_PARTECIPANTI, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Imposta i valori dei campi della proposta mantenendo l'ordine
     * campiBase → campiComuni → campiSpecifici (Smart Reordering).
     * I campi extra non riconosciuti vengono accodati in fondo.
     */
    public void putAllValoriCampi(Map<String, String> valori) {
        valoriCampi.putAll(valori);

        Map<String, String> temp = new HashMap<>(valoriCampi);
        valoriCampi.clear();

        for (Campo c : getCampi()) {
            String nomeCampo = c.getNome();
            if (temp.containsKey(nomeCampo)) {
                valoriCampi.put(nomeCampo, temp.remove(nomeCampo));
            }
        }

        valoriCampi.putAll(temp);
    }

    /**
     * @return la chiave di identità di questa proposta per il rilevamento duplicati
     */
    @JsonIgnore
    public String getChiaveIdentita() {
        return chiaveIdentita(valoriCampi);
    }
}
