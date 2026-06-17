package it.unibs.ingsoft.v3.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.*;

/**
 * DTO serializzabile per il catalogo di campi e categorie.
 * Non contiene logica di dominio: tutte le operazioni di business risiedono nel livello servizio.
 * Le mutazioni strutturali (aggiungi/rimuovi/sostituisci) sono mantenute qui affinché
 * il servizio non debba ricostruire l'intera lista ad ogni modifica.
 *
 * <p>Invariante: {@code campiBase != null}, {@code campiComuni != null}, {@code categorie != null}</p>
 */
public final class Catalogo {
    private final List<Campo> campiBase = new ArrayList<>();
    private final List<Campo> campiComuni = new ArrayList<>();
    private final List<Categoria> categorie = new ArrayList<>();

    private boolean campiBaseFissati;

    /**
     * Factory di deserializzazione Jackson.
     */
    @JsonCreator
    public static Catalogo fromJson(
            @JsonProperty("campiBase") List<Campo> campiBase,
            @JsonProperty("campiBaseFissati") boolean campiBaseFissati,
            @JsonProperty("campiComuni") List<Campo> campiComuni,
            @JsonProperty("categorie") List<Categoria> categorie) {
        Catalogo d = new Catalogo();
        if (campiBase != null) d.campiBase.addAll(campiBase);
        if (campiBaseFissati) d.campiBaseFissati = true;
        if (campiComuni != null) d.campiComuni.addAll(campiComuni);
        if (categorie != null) d.categorie.addAll(categorie);
        return d;
    }

    /**
     * Fissa i campi base (predefiniti più eventuali extra) in modo permanente.
     *
     * @throws IllegalStateException    se i campi base sono già stati fissati
     * @throws IllegalArgumentException se un campo extra è duplicato o già esistente globalmente
     * @pre !isCampiBaseFissati()
     * @post isCampiBaseFissati()
     */
    public void fissareCampiBase(List<Campo> base, List<Campo> extra) {
        if (campiBaseFissati)
            throw new IllegalStateException("Campi base già fissati.");

        campiBase.clear();

        Set<String> nomi = new HashSet<>();

        for (Campo c : base) {
            addNomeUnico(nomi, c.getNome());
            campiBase.add(c);
        }

        if (extra != null) {
            for (Campo c : extra) {
                if (c == null || c.getNome().isBlank()) continue;

                addNomeUnico(nomi, c.getNome());

                if (nomeEsistenteGlobale(c.getNome()))
                    throw new IllegalArgumentException("Campo già esistente: " + c.getNome());

                campiBase.add(c);
            }
        }

        campiBaseFissati = true;
    }

    private void addNomeUnico(Set<String> set, String nome) {
        if (!set.add(nome.toLowerCase()))
            throw new IllegalArgumentException("Duplicato: " + nome);
    }

    public boolean isCampiBaseFissati() {
        return campiBaseFissati;
    }

    /**
     * Aggiunge un campo comune al catalogo.
     *
     * @throws IllegalArgumentException se il nome è già presente globalmente
     * @pre !nomeEsistenteGlobale(campo.getNome())
     * @post getCampiComuni().contains(campo)
     */
    public void addCampoComune(Campo campo) {
        if (nomeEsistenteGlobale(campo.getNome()))
            throw new IllegalArgumentException("Campo già esistente.");

        campiComuni.add(campo);
    }

    /**
     * Rimuove il campo comune con il nome indicato (confronto senza distinzione tra maiuscole/minuscole).
     *
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoComune(String nome) {
        return campiComuni.removeIf(c -> c.getNome().equalsIgnoreCase(nome));
    }

    /**
     * Aggiorna il flag di obbligatorietà del campo comune indicato.
     *
     * @return {@code true} se trovato e aggiornato, {@code false} altrimenti
     */
    public boolean updateCampoComune(String nome, boolean obbligatorio) {
        for (int i = 0; i < campiComuni.size(); i++) {
            Campo c = campiComuni.get(i);
            if (c.getNome().equalsIgnoreCase(nome)) {
                campiComuni.set(i, c.withObbligatorio(obbligatorio));
                return true;
            }
        }
        return false;
    }

    /**
     * Crea e aggiunge una nuova categoria al catalogo.
     *
     * @throws IllegalArgumentException se la categoria è già presente
     * @post getCategorie().stream().anyMatch(c - > c.getNome ().equalsIgnoreCase(nome))
     */
    public Categoria addCategoria(String nome) {
        if (findCategoria(nome).isPresent())
            throw new IllegalArgumentException("Categoria già esistente.");

        Categoria c = new Categoria(nome);
        categorie.add(c);
        return c;
    }

    /**
     * Rimuove la categoria con il nome indicato.
     *
     * @return {@code true} se rimossa, {@code false} se non trovata
     */
    public boolean removeCategoria(String nome) {
        return categorie.removeIf(c -> c.getNome().equalsIgnoreCase(nome));
    }

    /**
     * Restituisce la categoria con il nome indicato.
     *
     * @throws IllegalArgumentException se non trovata
     */
    public Categoria getCategoriaOrThrow(String nome) {
        return findCategoria(nome)
                .orElseThrow(() -> new IllegalArgumentException("Categoria non trovata."));
    }

    private Optional<Categoria> findCategoria(String nome) {
        return categorie.stream()
                .filter(c -> c.getNome().equalsIgnoreCase(nome))
                .findFirst();
    }

    /**
     * Aggiunge un campo specifico alla categoria indicata.
     *
     * @throws IllegalArgumentException se il nome del campo esiste già globalmente o la categoria non esiste
     * @pre !nomeEsistenteGlobale(campo.getNome())
     */
    public void addCampoSpecifico(String categoria, Campo campo) {
        if (nomeEsistenteGlobale(campo.getNome()))
            throw new IllegalArgumentException("Campo già esistente.");

        getCategoriaOrThrow(categoria).addCampoSpecifico(campo);
    }

    /**
     * Rimuove un campo specifico dalla categoria indicata.
     *
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoSpecifico(String categoria, String nome) {
        return getCategoriaOrThrow(categoria).removeCampoSpecifico(nome);
    }

    /**
     * Aggiorna il flag di obbligatorietà del campo specifico indicato nella categoria.
     *
     * @return {@code true} se trovato e aggiornato, {@code false} altrimenti
     */
    public boolean updateCampoSpecifico(String categoria, String nome, boolean obbligatorio) {
        return getCategoriaOrThrow(categoria)
                .setObbligatorietaCampoSpecifico(nome, obbligatorio);
    }

    public List<Campo> getCampiBase() {
        return List.copyOf(campiBase);
    }

    public List<Campo> getCampiComuni() {
        return List.copyOf(campiComuni);
    }

    public List<Categoria> getCategorie() {
        return List.copyOf(categorie);
    }

    /**
     * Restituisce {@code true} se {@code nome} è già presente tra i campi base o comuni (confronto case-insensitive).
     */
    public boolean nomeEsistenteGlobale(String nome) {
        return campiBase.stream().anyMatch(c -> c.getNome().equalsIgnoreCase(nome)) ||
                campiComuni.stream().anyMatch(c -> c.getNome().equalsIgnoreCase(nome));
    }
}
