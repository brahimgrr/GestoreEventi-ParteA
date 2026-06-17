package it.unibs.ingsoft.v5.persistence.impl;

import it.unibs.ingsoft.v5.domain.Bacheca;
import it.unibs.ingsoft.v5.persistence.api.IBachecaRepository;

import java.nio.file.Path;

/**
 * Implementazione JSON su file di {@link it.unibs.ingsoft.v5.persistence.api.IBachecaRepository}.
 */
public final class FileBachecaRepository
        extends AbstractFileRepository<Bacheca>
        implements IBachecaRepository {
    private Bacheca cached;

    public FileBachecaRepository(Path path) {
        super(path, Bacheca.class, Bacheca::new);
    }

    @Override
    public Bacheca get() {
        if (cached == null) {
            cached = load();
        }
        return cached;
    }

    @Override
    public void save() {
        if (cached != null) {
            super.save(cached);
        }
    }
}
