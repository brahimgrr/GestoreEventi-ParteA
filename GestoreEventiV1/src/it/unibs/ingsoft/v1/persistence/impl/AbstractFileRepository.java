package it.unibs.ingsoft.v1.persistence.impl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Classe base generica per repository JSON su file.
 * Incapsula tutta la logica di I/O (caricamento + salvataggio atomico) così che le sottoclassi
 * debbano solo dichiarare il parametro di tipo e fornire una factory per il valore predefinito.
 *
 * <p>Si usa JSON invece della serializzazione Java perché:
 * <ul>
 *   <li>è leggibile e debuggabile</li>
 *   <li>l'evoluzione dello schema è sicura: i campi sconosciuti vengono ignorati per default</li>
 *   <li>non c'è fragilità da {@code serialVersionUID}</li>
 * </ul>
 * </p>
 *
 * <p>Invariante: {@code path}, {@code type} e {@code defaultValue} non sono mai null.</p>
 */
abstract class AbstractFileRepository<T> {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path path;
    private final Class<T> type;
    private final Supplier<T> defaultValue;

    /**
     * @pre path != null &amp;&amp; type != null &amp;&amp; defaultValue != null
     */
    protected AbstractFileRepository(Path path, Class<T> type, Supplier<T> defaultValue) {
        this.path = Objects.requireNonNull(path);
        this.type = Objects.requireNonNull(type);
        this.defaultValue = Objects.requireNonNull(defaultValue);
    }

    /**
     * Carica il dato dal file JSON, oppure restituisce il valore predefinito se il file non esiste.
     *
     * @return il dato caricato o il valore predefinito; mai {@code null}
     */
    public T load() {
        if (!Files.exists(path))
            return defaultValue.get();

        try {
            return MAPPER.readValue(path.toFile(), type);
        } catch (IOException e) {
            System.err.println("[WARN] Impossibile leggere " + path + ": " + e.getMessage()
                    + " — avvio con stato vuoto.");
            return defaultValue.get();
        }
    }

    /**
     * Salva il dato su file JSON in modo atomico tramite file temporaneo.
     *
     * @throws UncheckedIOException se la scrittura su disco fallisce
     * @pre data != null
     */
    public void save(T data) {
        Objects.requireNonNull(data);

        try {
            if (path.getParent() != null)
                Files.createDirectories(path.getParent());

            Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
            MAPPER.writeValue(tmp.toFile(), data);
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossibile salvare i dati in: " + path, e);
        }
    }
}
