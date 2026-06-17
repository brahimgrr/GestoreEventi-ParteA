package it.unibs.ingsoft.v1.application;

import it.unibs.ingsoft.v1.domain.*;
import it.unibs.ingsoft.v1.persistence.api.ICatalogoRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Gestisce i campi base, i campi comuni, le categorie e i campi specifici del catalogo.
 *
 * <p>Invariante: {@code repo != null}.</p>
 */
public final class CatalogoService {

    private final ICatalogoRepository repo;

    /**
     * @pre repo != null
     */
    public CatalogoService(ICatalogoRepository repo) {
        this.repo = Objects.requireNonNull(repo);
    }

    private Catalogo catalogo() {
        return repo.get();
    }

    public boolean nomeEsistente(String nome) {
        return catalogo().nomeEsistenteGlobale(nome);
    }

    /**
     * Inizializza i campi base con i soli campi predefiniti dalla specifica, senza extra.
     *
     * @post !getCampiBase().isEmpty()
     */
    public void initiateCampiBase() {
        catalogo().fissareCampiBase(
                Arrays.stream(CampoBaseDefinito.values())
                        .map(CampoBaseDefinito::toCampo)
                        .collect(Collectors.toList()),
                null
        );
        repo.save();
    }

    /**
     * Inizializza i campi base aggiungendo eventuali campi extra oltre a quelli predefiniti.
     *
     * @pre extra != null &amp;&amp; tipi != null
     * @post !getCampiBase().isEmpty()
     */
    public void addCampiBaseConExtra(List<String> nomi, List<TipoDato> tipi) {
        List<Campo> extra = IntStream.range(0, nomi.size())
                .mapToObj(i -> new Campo(
                        nomi.get(i).trim(),
                        TipoCampo.BASE,
                        tipi.get(i),
                        true))
                .collect(Collectors.toList());

        catalogo().fissareCampiBase(
                Arrays.stream(CampoBaseDefinito.values())
                        .map(CampoBaseDefinito::toCampo)
                        .collect(Collectors.toList()),
                extra
        );
        repo.save();
    }

    public List<Campo> getCampiBase() {
        return catalogo().getCampiBase();
    }

    /**
     * Aggiunge un campo comune al catalogo e persiste.
     *
     * @throws IllegalArgumentException se il nome è già esistente nel catalogo
     * @pre nome != null &amp;&amp; !nome.isBlank() &amp;&amp; tipo != null
     * @post getCampiComuni() contiene un campo con nome {@code nome.trim()}
     */
    public void addCampoComune(String nome, TipoDato tipo, boolean obbligatorio) {
        catalogo().addCampoComune(
                new Campo(nome.trim(), TipoCampo.COMUNE, tipo, obbligatorio)
        );
        repo.save();
    }

    /**
     * Rimuove il campo comune con il nome indicato.
     *
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoComune(String nome) {
        boolean changed = catalogo().removeCampoComune(nome);
        if (changed) repo.save();
        return changed;
    }

    /**
     * Aggiorna l'obbligatorietà del campo comune indicato.
     *
     * @return {@code true} se aggiornato, {@code false} se non trovato
     */
    public boolean setObbligatorietaCampoComune(String nome, boolean obbligatorio) {
        boolean changed = catalogo().updateCampoComune(nome, obbligatorio);
        if (changed) repo.save();
        return changed;
    }

    public List<Campo> getCampiComuni() {
        return catalogo().getCampiComuni();
    }

    /**
     * Crea una nuova categoria nel catalogo e persiste.
     *
     * @throws IllegalArgumentException se esiste già una categoria con lo stesso nome
     * @pre nome != null &amp;&amp; !nome.isBlank()
     * @post getCategorie() contiene una categoria con nome {@code nome.trim()}
     */
    public Categoria createCategoria(String nome) {
        Categoria c = catalogo().addCategoria(nome);
        repo.save();
        return c;
    }

    /**
     * Rimuove la categoria con il nome indicato insieme ai suoi campi specifici.
     *
     * @return {@code true} se rimossa, {@code false} se non trovata
     */
    public boolean removeCategoria(String nome) {
        boolean changed = catalogo().removeCategoria(nome);
        if (changed) repo.save();
        return changed;
    }

    public List<Categoria> getCategorie() {
        return catalogo().getCategorie();
    }

    /**
     * Aggiunge un campo specifico alla categoria indicata e persiste.
     *
     * @throws IllegalArgumentException se il nome è già esistente o la categoria non esiste
     * @pre categoria != null &amp;&amp; nome != null &amp;&amp; !nome.isBlank() &amp;&amp; tipo != null
     */
    public void addCampoSpecifico(String categoria, String nome, TipoDato tipo, boolean obbligatorio) {
        catalogo().addCampoSpecifico(
                categoria,
                new Campo(nome.trim(), TipoCampo.SPECIFICO, tipo, obbligatorio)
        );
        repo.save();
    }

    /**
     * Rimuove il campo specifico dalla categoria indicata.
     *
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoSpecifico(String categoria, String nome) {
        boolean changed = catalogo().removeCampoSpecifico(categoria, nome);
        if (changed) repo.save();
        return changed;
    }

    /**
     * Aggiorna l'obbligatorietà del campo specifico nella categoria indicata.
     *
     * @return {@code true} se aggiornato, {@code false} se non trovato
     */
    public boolean setObbligatorietaCampoSpecifico(String categoria, String nome, boolean obbligatorio) {
        boolean changed = catalogo().updateCampoSpecifico(categoria, nome, obbligatorio);
        if (changed) repo.save();
        return changed;
    }
}