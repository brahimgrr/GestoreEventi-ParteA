package it.unibs.ingsoft.v2.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Rappresenta una categoria di evento. Ogni categoria ha un nome univoco e un elenco
 * di campi specifici (ordinati alfabeticamente per nome).
 *
 * <p>Invariante: {@code nome != null && !nome.isBlank()}, {@code campiSpecifici != null}
 * e i campi specifici sono sempre mantenuti in ordine alfabetico (case-insensitive).</p>
 */
public final class Categoria {
    private final String nome;
    private final List<Campo> campiSpecifici;

    public Categoria(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Il nome della categoria non può essere vuoto.");
        this.nome = nome.trim();
        this.campiSpecifici = new ArrayList<>();
    }

    public Categoria(Categoria oldCategoria) {
        this.nome = oldCategoria.nome;
        this.campiSpecifici = oldCategoria.campiSpecifici.stream().map(Campo::new).toList();
    }

    /**
     * Factory di deserializzazione Jackson. Ripristina il nome e i campi specifici.
     */
    @JsonCreator
    public static Categoria fromJson(
            @JsonProperty("nome") String nome,
            @JsonProperty("campiSpecifici") List<Campo> campiSpecifici) {
        Categoria cat = new Categoria(nome);
        if (campiSpecifici != null)
            cat.campiSpecifici.addAll(campiSpecifici);
        return cat;
    }

    public String getNome() {
        return nome;
    }

    public List<Campo> getCampiSpecifici() {
        return Collections.unmodifiableList(campiSpecifici);
    }

    /**
     * Aggiunge un campo specifico a questa categoria.
     *
     * @throws IllegalArgumentException se il tipo del campo non è SPECIFICO o il nome è duplicato
     * @pre campoSpecifico.getTipo() == TipoCampo.SPECIFICO
     * @pre nessun campo specifico esistente ha lo stesso nome (case-insensitive)
     * @post getCampiSpecifici() è ordinato alfabeticamente
     */
    public void addCampoSpecifico(Campo campoSpecifico) {
        if (campoSpecifico.getTipo() != TipoCampo.SPECIFICO)
            throw new IllegalArgumentException("Solo campi di tipo SPECIFICO possono essere aggiunti a una categoria.");
        if (containsCampo(campoSpecifico.getNome()))
            throw new IllegalArgumentException(
                    "La categoria \"" + nome + "\" ha già un campo chiamato \"" + campoSpecifico.getNome() + "\".");

        campiSpecifici.add(campoSpecifico);
        campiSpecifici.sort(Comparator.comparing(Campo::getNome, String.CASE_INSENSITIVE_ORDER));
    }

    /**
     * Rimuove il campo specifico con il nome indicato (case-insensitive).
     *
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoSpecifico(String nomeCampo) {
        return campiSpecifici.removeIf(c -> c.getNome().equalsIgnoreCase(nomeCampo));
    }

    /**
     * Aggiorna il flag di obbligatorietà del campo specifico indicato.
     * Sostituisce l'istanza esistente (immutabile) tramite {@link Campo#withObbligatorio(boolean)}.
     *
     * @return {@code true} se trovato e aggiornato, {@code false} altrimenti
     */
    public boolean setObbligatorietaCampoSpecifico(String nomeCampo, boolean obbligatorio) {
        for (int i = 0; i < campiSpecifici.size(); i++) {
            if (campiSpecifici.get(i).getNome().equalsIgnoreCase(nomeCampo)) {
                campiSpecifici.set(i, campiSpecifici.get(i).withObbligatorio(obbligatorio));
                return true;
            }
        }
        return false;
    }

    private boolean containsCampo(String nomeCampo) {
        return campiSpecifici.stream().anyMatch(c -> c.getNome().equalsIgnoreCase(nomeCampo));
    }

    /**
     * Uguaglianza per nome, senza distinzione tra maiuscole e minuscole.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Categoria)) return false;
        return nome.equalsIgnoreCase(((Categoria) obj).nome);
    }

    @Override
    public int hashCode() {
        return nome.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return nome;
    }
}
