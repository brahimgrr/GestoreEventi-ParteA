package it.unibs.ingsoft.v4.application;

import it.unibs.ingsoft.v4.domain.*;
import it.unibs.ingsoft.v4.persistence.api.ICatalogoRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Gestisce campi base, campi comuni, categorie e campi specifici.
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

    /**
     * @return {@code true} se il nome è già usato da un campo base o comune
     */
    public boolean nomeEsistente(String nome) {
        return catalogo().nomeEsistenteGlobale(nome);
    }

    /**
     * Fissa i campi base predefiniti (senza campi extra).
     *
     * @throws IllegalStateException se i campi base sono già stati fissati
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
     * Fissa i campi base predefiniti aggiungendo i campi extra indicati.
     *
     * @throws IllegalStateException    se i campi base sono già stati fissati
     * @throws IllegalArgumentException se sono presenti nomi duplicati o già esistenti
     * @pre nomi.size() == tipi.size()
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

    /**
     * @return lista immutabile dei campi base
     */
    public List<Campo> getCampiBase() {
        return catalogo().getCampiBase();
    }

    /**
     * @throws IllegalArgumentException se il nome è già usato globalmente
     */
    public void addCampoComune(String nome, TipoDato tipo, boolean obbligatorio) {
        catalogo().addCampoComune(
                new Campo(nome.trim(), TipoCampo.COMUNE, tipo, obbligatorio)
        );
        repo.save();
    }

    /**
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoComune(String nome) {
        boolean changed = catalogo().removeCampoComune(nome);
        if (changed) repo.save();
        return changed;
    }

    /**
     * @return {@code true} se aggiornato, {@code false} se non trovato
     */
    public boolean setObbligatorietaCampoComune(String nome, boolean obbligatorio) {
        boolean changed = catalogo().updateCampoComune(nome, obbligatorio);
        if (changed) repo.save();
        return changed;
    }

    /**
     * @return lista immutabile dei campi comuni
     */
    public List<Campo> getCampiComuni() {
        return catalogo().getCampiComuni();
    }

    /**
     * @throws IllegalArgumentException se la categoria esiste già
     */
    public Categoria createCategoria(String nome) {
        Categoria c = catalogo().addCategoria(nome);
        repo.save();
        return c;
    }

    /**
     * @return {@code true} se rimossa, {@code false} se non trovata
     */
    public boolean removeCategoria(String nome) {
        boolean changed = catalogo().removeCategoria(nome);
        if (changed) repo.save();
        return changed;
    }

    /**
     * @return lista immutabile delle categorie
     */
    public List<Categoria> getCategorie() {
        return catalogo().getCategorie();
    }

    /**
     * @throws IllegalArgumentException se il nome è già usato globalmente o la categoria non esiste
     */
    public void addCampoSpecifico(String categoria, String nome, TipoDato tipo, boolean obbligatorio) {
        catalogo().addCampoSpecifico(
                categoria,
                new Campo(nome.trim(), TipoCampo.SPECIFICO, tipo, obbligatorio)
        );
        repo.save();
    }

    /**
     * @return {@code true} se rimosso, {@code false} se non trovato
     */
    public boolean removeCampoSpecifico(String categoria, String nome) {
        boolean changed = catalogo().removeCampoSpecifico(categoria, nome);
        if (changed) repo.save();
        return changed;
    }

    /**
     * @return {@code true} se aggiornato, {@code false} se non trovato
     */
    public boolean setObbligatorietaCampoSpecifico(String categoria, String nome, boolean obbligatorio) {
        boolean changed = catalogo().updateCampoSpecifico(categoria, nome, obbligatorio);
        if (changed) repo.save();
        return changed;
    }
}
